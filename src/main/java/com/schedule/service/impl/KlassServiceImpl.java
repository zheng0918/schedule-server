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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KlassServiceImpl extends ServiceImpl<KlassMapper, Klass> implements KlassService {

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
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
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
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        return getByUser(userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(long userId, long id) {
        requireOwned(userId, id);
        long inUse = scheduleMapper.selectCount(Wrappers.<Schedule>lambdaQuery().eq(Schedule::getKlassId, id));
        if (inUse > 0) {
            throw new BizException(ErrorCode.KLASS_IN_USE);
        }
        removeById(id);
    }

    @Override
    public KlassVO getByUser(long userId, long id) {
        KlassMapper.KlassJoinRow row = baseMapper.selectOneWithCampus(userId, id);
        if (row == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return rowToVO(row);
    }

    private Klass requireOwned(long userId, long id) {
        Klass klass = getById(id);
        if (klass == null || !klass.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return klass;
    }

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
