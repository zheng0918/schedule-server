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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * {@link CampusService} 实现：校区 CRUD，所有方法按 user_id 做权限隔离。
 *
 * <p>同名约束依赖数据库唯一键 {@code uk_campus_user_name}：捕获 {@link DuplicateKeyException}
 * 翻译为 {@code NAME_DUPLICATE}，避免业务层先查后写的竞态。
 */
@Service
@RequiredArgsConstructor
public class CampusServiceImpl extends ServiceImpl<CampusMapper, Campus> implements CampusService {

    private static final Logger log = LoggerFactory.getLogger(CampusServiceImpl.class);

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
            // 同用户重名：由 DB 唯一键兜底，翻译为业务错误码。
            log.error("campus create 重名 userId={} name={}", userId, campus.getName());
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        log.info("campus created userId={} campusId={}", userId, campus.getId());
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
            log.error("campus update 重名 userId={} campusId={} name={}", userId, id, exists.getName());
            throw new BizException(ErrorCode.NAME_DUPLICATE);
        }
        log.info("campus updated userId={} campusId={}", userId, id);
        return getByUser(userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(long userId, long id) {
        requireOwned(userId, id);
        // 校区下仍有班级则禁删；前端需先把班级迁走或删掉。
        long inUse = klassMapper.selectCount(Wrappers.<Klass>lambdaQuery().eq(Klass::getCampusId, id));
        if (inUse > 0) {
            log.error("campus delete 被拒：仍有班级 userId={} campusId={} klassCount={}", userId, id, inUse);
            throw new BizException(ErrorCode.CAMPUS_IN_USE);
        }
        removeById(id);
        log.info("campus deleted userId={} campusId={}", userId, id);
    }

    @Override
    public CampusVO getByUser(long userId, long id) {
        return toVO(requireOwned(userId, id));
    }

    /**
     * 校验校区存在且归属当前用户；不通过统一抛 NOT_FOUND（不区分"不存在"与"无权限"以避免侧信道）。
     */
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
