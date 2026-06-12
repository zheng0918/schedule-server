package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.CampusRequest;
import com.schedule.entity.Campus;
import com.schedule.vo.CampusVO;

import java.util.List;

public interface CampusService extends IService<Campus> {

    List<CampusVO> listByUser(long userId);

    CampusVO create(long userId, CampusRequest request);

    CampusVO update(long userId, long id, CampusRequest request);

    void delete(long userId, long id);

    CampusVO getByUser(long userId, long id);
}
