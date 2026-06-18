package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.dto.KlassRequest;
import com.schedule.entity.Campus;
import com.schedule.entity.Klass;
import com.schedule.entity.Schedule;
import com.schedule.mapper.CampusMapper;
import com.schedule.mapper.KlassMapper;
import com.schedule.mapper.ScheduleMapper;
import com.schedule.service.KlassService;
import com.schedule.vo.KlassVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * {@link KlassService} 实现：班级 CRUD。
 *
 * <p>列表和详情走 {@code KlassMapper} 自定义 join 查询，一次拿到校区名避免 N+1。
 * 删除前检查班级下是否仍有 schedule 行，是则禁删。
 */
@Service
@RequiredArgsConstructor
public class KlassServiceImpl extends ServiceImpl<KlassMapper, Klass> implements KlassService {

    private static final Logger log = LoggerFactory.getLogger(KlassServiceImpl.class);

    private final CampusMapper campusMapper;
    private final ScheduleMapper scheduleMapper;

    @Override
    public List<KlassVO> listByUser(long userId) {
        return baseMapper.selectListWithCampus(userId).stream()
            .map(this::rowToVO)
            .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KlassVO create(long userId, KlassRequest request) {
        requireCampus(userId, request.getCampusId());
        Klass klass = new Klass();
        klass.setUserId(userId);
        klass.setCampusId(request.getCampusId());
        klass.setName(request.getName().trim());
        klass.setFeeMode(request.getFeeMode());
        klass.setFeeAmount(request.getFeeAmount());
        klass.setColorTag(request.getColorTag());
        try {
            save(klass);
        } catch (DuplicateKeyException e) {
            log.error("klass create 重名 userId={} name={}", userId, klass.getName());
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        log.info("klass created userId={} klassId={} campusId={}", userId, klass.getId(), klass.getCampusId());
        return getByUser(userId, klass.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KlassVO update(long userId, long id, KlassRequest request) {
        Klass exists = requireOwned(userId, id);
        requireCampus(userId, request.getCampusId());
        exists.setCampusId(request.getCampusId());
        exists.setName(request.getName().trim());
        exists.setFeeMode(request.getFeeMode());
        exists.setFeeAmount(request.getFeeAmount());
        exists.setColorTag(request.getColorTag());
        try {
            updateById(exists);
        } catch (DuplicateKeyException e) {
            log.error("klass update 重名 userId={} klassId={} name={}", userId, id, exists.getName());
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        log.info("klass updated userId={} klassId={}", userId, id);
        return getByUser(userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(long userId, long id) {
        requireOwned(userId, id);
        // 班级下仍有 schedule 时禁删；前端要么改课表的班级，要么先删 schedule。
        long inUse = scheduleMapper.selectCount(Wrappers.<Schedule>lambdaQuery().eq(Schedule::getKlassId, id));
        if (inUse > 0) {
            log.error("klass delete 被拒：仍有课表 userId={} klassId={} scheduleCount={}", userId, id, inUse);
            throw new BizException(ErrorCode.KLASS_IN_USE);
        }
        removeById(id);
        log.info("klass deleted userId={} klassId={}", userId, id);
    }

    @Override
    public KlassVO getByUser(long userId, long id) {
        KlassMapper.KlassJoinRow row = baseMapper.selectOneWithCampus(userId, id);
        if (row == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return rowToVO(row);
    }

    /** 校验班级存在且属于当前用户。 */
    private Klass requireOwned(long userId, long id) {
        Klass klass = getById(id);
        if (klass == null || !klass.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return klass;
    }

    /** 校验请求的 campusId 存在且属于当前用户，避免跨用户挂班级。 */
    private void requireCampus(long userId, long campusId) {
        long count = campusMapper.selectCount(Wrappers.<Campus>lambdaQuery()
            .eq(Campus::getId, campusId)
            .eq(Campus::getUserId, userId));
        if (count == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "校区不存在");
        }
    }

    private KlassVO rowToVO(KlassMapper.KlassJoinRow row) {
        return new KlassVO(row.id(), row.name(), row.campusId(), row.campusName(),
            row.feeMode(), row.feeAmount(), row.colorTag());
    }
}
