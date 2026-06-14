package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.entity.Schedule;
import com.schedule.vo.StatsDetailVO;
import com.schedule.vo.StatsFeeDetailVO;
import com.schedule.vo.StatsHistoryVO;
import com.schedule.vo.StatsSummaryVO;

import java.time.YearMonth;

/**
 * 课表 / 费用统计服务。
 *
 * <p>本服务跨多个实体（Schedule + Klass + Campus）做聚合统计；
 * 按规则强制声明 IService 时以 Schedule 为主聚合体，不代表真正在做 schedule 的 CRUD。
 *
 * <p>所有方法只做查询，没有写操作。
 */
public interface StatsService extends IService<Schedule> {

    /** 顶部摘要：本周/本月课时、上月对比、班级/校区数、本月预估费用。 */
    StatsSummaryVO summary(long userId, YearMonth month);

    /** 班级维度的统计明细：每个班级的课时、累计分钟、应收、占比。 */
    StatsDetailVO detail(long userId, YearMonth month);

    /** 每节课的收费明细：按时间倒序列出，给账单页用。 */
    StatsFeeDetailVO feeDetail(long userId, YearMonth month);

    /** 历史课表：按月查询，带周几/状态文案。 */
    StatsHistoryVO history(long userId, YearMonth month);
}
