package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.entity.Schedule;
import com.schedule.vo.StatsDetailVO;
import com.schedule.vo.StatsFeeDetailVO;
import com.schedule.vo.StatsHistoryVO;
import com.schedule.vo.StatsSummaryVO;

import java.time.YearMonth;

/**
 * 课表/费用统计服务。
 * 由于本服务跨多个实体（Schedule + Klass + Campus）聚合统计，
 * 按规则强制声明 IService 时以 Schedule 为主聚合体。
 */
public interface StatsService extends IService<Schedule> {

    StatsSummaryVO summary(long userId, YearMonth month);

    StatsDetailVO detail(long userId, YearMonth month);

    StatsFeeDetailVO feeDetail(long userId, YearMonth month);

    StatsHistoryVO history(long userId, YearMonth month);
}
