package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.dto.ScheduleRequest;
import com.schedule.entity.Klass;
import com.schedule.entity.Schedule;
import com.schedule.mapper.KlassMapper;
import com.schedule.mapper.ScheduleMapper;
import com.schedule.service.ScheduleService;
import com.schedule.vo.ScheduleVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * {@link ScheduleService} 实现：课表的日历查询与单条 CRUD。
 *
 * <p>手工新增走 {@link #create}，source = MANUAL；
 * AI 解析批量落库走 {@link #createAi}，source = AI，便于 undo 时全量回滚。
 */
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements ScheduleService {

    private static final Logger log = LoggerFactory.getLogger(ScheduleServiceImpl.class);

    /** 课表来源：手工创建。 */
    private static final String SOURCE_MANUAL = "MANUAL";

    /** 课表来源：AI 解析批量落库。 */
    private static final String SOURCE_AI = "AI";

    private final KlassMapper klassMapper;

    @Override
    public List<ScheduleVO> listByUser(long userId, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "end < start");
        }
        return baseMapper.selectByUserAndDateRange(userId, start, end).stream()
            .map(this::rowToVO)
            .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduleVO create(long userId, ScheduleRequest request) {
        return saveSchedule(userId, request, SOURCE_MANUAL);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduleVO createAi(long userId, ScheduleRequest request) {
        return saveSchedule(userId, request, SOURCE_AI);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduleVO update(long userId, long id, ScheduleRequest request) {
        Schedule exists = requireOwned(userId, id);
        validate(userId, request);
        exists.setKlassId(request.getKlassId());
        exists.setCourseDate(request.getCourseDate());
        exists.setStartTime(request.getStartTime());
        exists.setEndTime(request.getEndTime());
        exists.setNote(request.getNote());
        updateById(exists);
        log.info("schedule updated userId={} scheduleId={}", userId, id);
        return getByUser(userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(long userId, long id) {
        requireOwned(userId, id);
        removeById(id);
        log.info("schedule deleted userId={} scheduleId={}", userId, id);
    }

    @Override
    public ScheduleVO getByUser(long userId, long id) {
        ScheduleMapper.ScheduleJoinRow row = baseMapper.selectOneWithJoin(userId, id);
        if (row == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return rowToVO(row);
    }

    /** create / createAi 的共享落库逻辑：先校验再插入，返回带 join 信息的 VO。 */
    private ScheduleVO saveSchedule(long userId, ScheduleRequest request, String source) {
        validate(userId, request);
        Schedule schedule = new Schedule();
        schedule.setUserId(userId);
        schedule.setKlassId(request.getKlassId());
        schedule.setCourseDate(request.getCourseDate());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setNote(request.getNote());
        schedule.setSource(source);
        save(schedule);
        log.info("schedule created userId={} scheduleId={} klassId={} source={}",
            userId, schedule.getId(), request.getKlassId(), source);
        return getByUser(userId, schedule.getId());
    }

    /** 校验时间合法 + 班级归属当前用户。结束时间必须晚于开始时间（DB CHECK 也保证）。 */
    private void validate(long userId, ScheduleRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BizException(ErrorCode.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
        long count = klassMapper.selectCount(Wrappers.<Klass>lambdaQuery()
            .eq(Klass::getId, request.getKlassId())
            .eq(Klass::getUserId, userId));
        if (count == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "班级不存在");
        }
    }

    private Schedule requireOwned(long userId, long id) {
        Schedule schedule = getById(id);
        if (schedule == null || !schedule.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return schedule;
    }

    private ScheduleVO rowToVO(ScheduleMapper.ScheduleJoinRow row) {
        return new ScheduleVO(row.id(), row.courseDate(), row.startTime(), row.endTime(),
            row.klassId(), row.klassName(), row.campusId(), row.campusName(),
            row.colorTag(), row.note(), row.source());
    }
}
