package com.schedule.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 全局配置。
 *
 * <p>注册分页插件（PostgreSQL 方言）。当前接口都没用分页（列表按日期范围 / id 范围裁剪），
 * 但保留分页能力，方便后续按页查询时直接用 {@code Page<T>}。
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 分页拦截器：自动改写 SQL，给 {@code IPage} 入参的查询加 LIMIT/OFFSET。
     * 必须指定 DbType，否则在 PG 上 SQL 改写会出错。
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.POSTGRE_SQL));
        return interceptor;
    }
}
