package com.schedule.dto;

/**
 * AI 解析请求体 —— 对应 {@code POST /api/ai/parse}。
 *
 * <p>用户输入的原始口述/文字（如"下周三下午在春熙校区有钢琴课"），
 * 后端把它和用户已有 campus/klass 列表一起送进 DeepSeek 做结构化抽取。
 *
 * @param text 用户口述/文字，原样透传给模型
 */
public record AiParseRequest(String text) {
}
