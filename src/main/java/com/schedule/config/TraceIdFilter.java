package com.schedule.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * 请求链路 ID 过滤器：为每个请求分配 traceId 写入 {@link MDC}，并打统一访问日志。
 *
 * <p>注册为最高优先级，早于 {@code AuthInterceptor} 执行，保证鉴权失败等早期日志也带 traceId。
 *
 * <p>traceId 来源：优先复用上游网关透传的请求头 {@code X-Trace-Id}，缺失时本地生成短 ID；
 * 处理完成后回写到响应头 {@code X-Trace-Id}，便于前端 / 排障按 ID 对账。
 *
 * <p>访问日志只记录 method / path / 状态码 / 耗时，<b>不</b>记录请求体或响应体，避免泄露敏感数据与产生噪音；
 * 未捕获异常的完整堆栈由 {@code GlobalExceptionHandler} 兜底记录。
 *
 * <p>必须在 finally 中清理 MDC，否则线程池复用会把 traceId 串到后续请求（与 {@code UserContext.clear()} 同理）。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceIdFilter.class);

    /** MDC 与日志 pattern 中引用的键名（见 logback-spring.xml 的 %X{traceId}）。 */
    private static final String TRACE_ID = "traceId";

    /** 链路 ID 请求 / 响应头名。 */
    private static final String TRACE_HEADER = "X-Trace-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = resolveTraceId(request);
        MDC.put(TRACE_ID, traceId);
        response.setHeader(TRACE_HEADER, traceId);

        long startMs = System.currentTimeMillis();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        log.info("--> {} {}", method, uri);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long cost = System.currentTimeMillis() - startMs;
            log.info("<-- {} {} {} {}ms", method, uri, response.getStatus(), cost);
            MDC.remove(TRACE_ID);
        }
    }

    /** 取上游透传的 traceId（去空白），缺失则生成 12 位短 ID（UUID 去连字符截断）。 */
    private String resolveTraceId(HttpServletRequest request) {
        String header = request.getHeader(TRACE_HEADER);
        if (header != null && !header.isBlank()) {
            return header.trim();
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
