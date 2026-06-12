package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.dto.CampusRequest;
import com.schedule.entity.Campus;
import com.schedule.entity.Klass;
import com.schedule.mapper.CampusMapper;
import com.schedule.mapper.KlassMapper;
import com.schedule.service.CampusService;
import com.schedule.vo.CampusVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampusServiceImpl extends ServiceImpl<CampusMapper, Campus> implements CampusService {

    private final KlassMapper klassMapper;

    @Override
    public List<CampusVO> listByUser(long userId) {
        List<Campus> rows = list(Wrappers.<Campus>lambdaQuery()
            .eq(Campus::getUserId, userId)
            .orderByAsc(Campus::getId));
        return rows.stream().map(this::toVO).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CampusVO create(long userId, CampusRequest request) {
        Campus campus = new Campus();
        campus.setUserId(userId);
        campus.setName(request.getName().trim());
        campus.setAddress(request.getAddress());
        campus.setRemark(request.getRemark());
        try {
            save(campus);
        } catch (DuplicateKeyException e) {
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        return getByUser(userId, campus.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CampusVO update(long userId, long id, CampusRequest request) {
        Campus exists = requireOwned(userId, id);
        exists.setName(request.getName().trim());
        exists.setAddress(request.getAddress());
        exists.setRemark(request.getRemark());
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
        long inUse = klassMapper.selectCount(Wrappers.<Klass>lambdaQuery().eq(Klass::getCampusId, id));
        if (inUse > 0) {
            throw new BizException(ErrorCode.CAMPUS_IN_USE);
        }
        removeById(id);
    }

    @Override
    public CampusVO getByUser(long userId, long id) {
        return toVO(requireOwned(userId, id));
    }

    private Campus requireOwned(long userId, long id) {
        Campus campus = getById(id);
        if (campus == null || !campus.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return campus;
    }

    private CampusVO toVO(Campus campus) {
        return new CampusVO(campus.getId(), campus.getName(), campus.getAddress(), campus.getRemark());
    }
}
