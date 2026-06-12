package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.ScheduleRequest;
import com.schedule.entity.Schedule;
import com.schedule.vo.ScheduleVO;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleService extends IService<Schedule> {

    List<ScheduleVO> listByUser(long userId, LocalDate start, LocalDate end);

    ScheduleVO create(long userId, ScheduleRequest request);

    ScheduleVO createAi(long userId, ScheduleRequest request);

    ScheduleVO update(long userId, long id, ScheduleRequest request);

    void delete(long userId, long id);

    ScheduleVO getByUser(long userId, long id);
}
