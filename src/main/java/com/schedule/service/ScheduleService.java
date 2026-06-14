package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.ScheduleRequest;
import com.schedule.entity.Schedule;
import com.schedule.vo.ScheduleVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 课表 Service：日历视图查询 + 单条 CRUD + AI 批量落库（{@link #createAi}）。
 *
 * <p>所有写操作受 {@code @Transactional} 保护。
 */
public interface ScheduleService extends IService<Schedule> {

    /**
     * 按日期范围列出当前用户的课表。
     * end < start 时抛 BAD_REQUEST。
     */
    List<ScheduleVO> listByUser(long userId, LocalDate start, LocalDate end);

    /** 手工新增一节课（source = MANUAL）。 */
    ScheduleVO create(long userId, ScheduleRequest request);

    /** AI 解析后批量落库的入口（source = AI），供 {@code AiServiceImpl.apply} 调用。 */
    ScheduleVO createAi(long userId, ScheduleRequest request);

    /** 更新一节课；不属于当前用户抛 NOT_FOUND。 */
    ScheduleVO update(long userId, long id, ScheduleRequest request);

    /** 删除一节课；不属于当前用户抛 NOT_FOUND。 */
    void delete(long userId, long id);

    /** 单条课表详情，附带班级 / 校区名。 */
    ScheduleVO getByUser(long userId, long id);
}
