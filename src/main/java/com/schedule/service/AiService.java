package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.AiApplyRequest;
import com.schedule.entity.Schedule;
import com.schedule.vo.AiApplyVO;
import com.schedule.vo.AiParseVO;
import com.schedule.vo.AiUndoVO;

/**
 * AI 排课解析服务：parse → apply → undo 三段式。
 *
 * <p>主要产物是 Schedule，按规则强制声明 IService 时以 Schedule 为主实体；
 * 不代表本服务在做 schedule 的常规 CRUD（那是 {@link ScheduleService} 的职责）。
 */
public interface AiService extends IService<Schedule> {

    /**
     * 解析用户文字描述：调用 DeepSeek chat completions，注入用户已有 campus/klass 上下文，
     * 返回结构化课表草稿（前端可编辑后再 apply）。
     *
     * @param userId 用户 ID
     * @param text 用户口述/文字
     * @return 解析结果（含 affectedRange / items / conflicts）
     */
    AiParseVO parse(long userId, String text);

    /**
     * 应用解析结果：把 items 全部落库；新 campus/klass 按名称创建；
     * 落库前把当前课表保存为 Redis 快照（7 天有效），供 undo 回滚。
     */
    AiApplyVO apply(long userId, AiApplyRequest request);

    /**
     * 回滚最近一次 apply：从 Redis 快照恢复用户课表，删除当前所有 schedule 行再批量写回。
     * 快照过期或不存在抛 SNAPSHOT_EXPIRED。
     */
    AiUndoVO undo(long userId);
}
