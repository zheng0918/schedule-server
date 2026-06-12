package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.KlassRequest;
import com.schedule.entity.Klass;
import com.schedule.vo.KlassVO;

import java.util.List;

public interface KlassService extends IService<Klass> {

    List<KlassVO> listByUser(long userId);

    KlassVO create(long userId, KlassRequest request);

    KlassVO update(long userId, long id, KlassRequest request);

    void delete(long userId, long id);

    KlassVO getByUser(long userId, long id);
}
