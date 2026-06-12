package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.entity.Campus;
import com.schedule.entity.Klass;
import com.schedule.entity.Schedule;
import com.schedule.mapper.CampusMapper;
import com.schedule.mapper.KlassMapper;
import com.schedule.mapper.ScheduleMapper;
import com.schedule.service.StatsService;
import com.schedule.vo.StatsDetailVO;
import com.schedule.vo.StatsFeeDetailVO;
import com.schedule.vo.StatsHistoryVO;
import com.schedule.vo.StatsSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements StatsService {

    private final KlassMapper klassMapper;
    private final CampusMapper campusMapper;

    @Override
    public StatsSummaryVO summary(long userId, YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();
        YearMonth prev = month.minusMonths(1);
        int monthSessions = baseMapper.countByUserAndDateRange(userId, monthStart, monthEnd);
        int prevSessions = baseMapper.countByUserAndDateRange(userId, prev.atDay(1), prev.atEndOfMonth());
        LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
        int weekSessions = baseMapper.countByUserAndDateRange(userId, weekStart, weekStart.plusDays(6));
        long klassCount = klassMapper.selectCount(Wrappers.<Klass>lambdaQuery().eq(Klass::getUserId, userId));
        long campusCount = campusMapper.selectCount(Wrappers.<Campus>lambdaQuery().eq(Campus::getUserId, userId));
        BigDecimal monthFee = detail(userId, month).total();
        return new StatsSummaryVO(
            weekSessions,
            monthSessions,
            monthSessions - prevSessions,
            (int) klassCount,
            (int) campusCount,
            monthFee
        );
    }

    @Override
    public StatsDetailVO detail(long userId, YearMonth month) {
        List<ScheduleMapper.FeeRow> rows = baseMapper.selectFeeRows(userId, month.atDay(1), month.atEndOfMonth());
        Map<Long, Accumulator> grouped = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ScheduleMapper.FeeRow row : rows) {
            long minutes = row.minutes().longValue();
            BigDecimal fee = computeFee(row.feeMode(), row.feeAmount(), minutes);
            total = total.add(fee);
            grouped.computeIfAbsent(row.klassId(), id -> new Accumulator(row.klassName(), row.campusName(), row.feeMode()))
                .add(minutes, fee);
        }
        int totalSessions = rows.size();
        List<StatsDetailVO.Row> out = new ArrayList<>();
        for (Map.Entry<Long, Accumulator> entry : grouped.entrySet()) {
            Accumulator a = entry.getValue();
            int percent = totalSessions == 0 ? 0 : (int) Math.round(a.sessions * 100.0 / totalSessions);
            out.add(new StatsDetailVO.Row(entry.getKey(), a.klassName, a.campusName, a.sessions,
                BigDecimal.valueOf(a.minutes), a.fee, a.feeMode, percent));
        }
        return new StatsDetailVO(out, total, totalSessions);
    }

    @Override
    public StatsFeeDetailVO feeDetail(long userId, YearMonth month) {
        List<StatsFeeDetailVO.Row> out = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ScheduleMapper.FeeRow row : baseMapper.selectFeeRows(userId, month.atDay(1), month.atEndOfMonth())) {
            BigDecimal fee = computeFee(row.feeMode(), row.feeAmount(), row.minutes().longValue());
            total = total.add(fee);
            out.add(new StatsFeeDetailVO.Row(row.scheduleId(), row.courseDate(), row.startTime(), row.endTime(),
                row.klassId(), row.klassName(), row.campusId(), row.campusName(), fee, row.feeMode()));
        }
        return new StatsFeeDetailVO(out, total);
    }

    @Override
    public StatsHistoryVO history(long userId, YearMonth month) {
        LocalDate today = LocalDate.now();
        List<StatsHistoryVO.Row> rows = baseMapper.selectHistoryRows(userId, month.atDay(1), month.atEndOfMonth()).stream()
            .map(row -> {
                String week = row.courseDate().getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.SIMPLIFIED_CHINESE);
                String status = row.courseDate().isBefore(today) ? "COMPLETED" : "SCHEDULED";
                return new StatsHistoryVO.Row(row.scheduleId(), row.courseDate(), week,
                    row.startTime(), row.endTime(), row.klassId(), row.klassName(),
                    row.campusId(), row.campusName(), status);
            })
            .toList();
        return new StatsHistoryVO(rows);
    }

    private BigDecimal computeFee(String mode, BigDecimal amount, long minutes) {
        if ("PER_HOUR".equals(mode)) {
            return amount.multiply(BigDecimal.valueOf(minutes)).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        }
        return amount;
    }

    private static final class Accumulator {
        final String klassName;
        final String campusName;
        final String feeMode;
        int sessions;
        long minutes;
        BigDecimal fee = BigDecimal.ZERO;

        Accumulator(String klassName, String campusName, String feeMode) {
            this.klassName = klassName;
            this.campusName = campusName;
            this.feeMode = feeMode;
        }

        void add(long minutes, BigDecimal fee) {
            this.sessions++;
            this.minutes += minutes;
            this.fee = this.fee.add(fee);
        }
    }
}
