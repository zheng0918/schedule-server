package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.KlassRequest;
import com.schedule.entity.Klass;
import com.schedule.vo.KlassVO;

import java.util.List;

/**
 * 班级 Service：当前用户范围内的班级 CRUD。
 *
 * <p>班级必须挂在用户名下的某个校区下；删除班级前必须确认其下没有课表。
 */
public interface KlassService extends IService<Klass> {

    /** 列出当前用户的全部班级，附带校区名（join）。 */
    List<KlassVO> listByUser(long userId);

    /** 新建班级；校区必须属于当前用户，名称重复抛 NAME_DUPLICATE。 */
    KlassVO create(long userId, KlassRequest request);

    /** 更新班级；不属于当前用户抛 NOT_FOUND；改后重名抛 NAME_DUPLICATE。 */
    KlassVO update(long userId, long id, KlassRequest request);

    /** 删除班级；班级下仍有课表时抛 KLASS_IN_USE。 */
    void delete(long userId, long id);

    /** 取单个班级详情（含校区名）；不属于当前用户抛 NOT_FOUND。 */
    KlassVO getByUser(long userId, long id);
}
