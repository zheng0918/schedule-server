package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.AiApplyRequest;
import com.schedule.entity.Schedule;
import com.schedule.vo.AiApplyVO;
import com.schedule.vo.AiParseVO;
import com.schedule.vo.AiUndoVO;

/**
 * AI 排课解析服务。
 * 主要产物是 Schedule，按规则强制声明 IService 时以 Schedule 为主实体。
 */
public interface AiService extends IService<Schedule> {

    AiParseVO parse(long userId, String text);

    AiApplyVO apply(long userId, AiApplyRequest request);

    AiUndoVO undo(long userId);
}
