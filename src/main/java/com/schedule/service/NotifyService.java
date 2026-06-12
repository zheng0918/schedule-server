package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.SubscribeRequest;
import com.schedule.entity.NotifySubscription;
import com.schedule.vo.SubscribeVO;

public interface NotifyService extends IService<NotifySubscription> {

    SubscribeVO subscribe(long userId, SubscribeRequest request);
}
