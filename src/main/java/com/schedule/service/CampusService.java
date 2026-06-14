package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.CampusRequest;
import com.schedule.entity.Campus;
import com.schedule.vo.CampusVO;

import java.util.List;

/**
 * 校区 Service：当前用户范围内的校区 CRUD。
 *
 * <p>所有操作必须按 user_id 做权限隔离；删除校区前必须确认其下没有班级。
 */
public interface CampusService extends IService<Campus> {

    /** 列出当前用户的全部校区，按 id 升序。 */
    List<CampusVO> listByUser(long userId);

    /** 新建校区；同用户下名称重复抛 NAME_DUPLICATE。 */
    CampusVO create(long userId, CampusRequest request);

    /** 更新校区；不属于当前用户抛 NOT_FOUND；改后重名抛 NAME_DUPLICATE。 */
    CampusVO update(long userId, long id, CampusRequest request);

    /** 删除校区；该校区下仍有班级时抛 CAMPUS_IN_USE。 */
    void delete(long userId, long id);

    /** 取单个校区详情；不属于当前用户抛 NOT_FOUND。 */
    CampusVO getByUser(long userId, long id);
}
