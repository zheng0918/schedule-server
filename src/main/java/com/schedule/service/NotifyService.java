package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.SubscribeRequest;
import com.schedule.entity.NotifySubscription;
import com.schedule.vo.SubscribeVO;

/**
 * 微信订阅消息 Service：配额累加 + 夜间扫描发送（在 ServiceImpl 中以 @Scheduled 实现）。
 */
public interface NotifyService extends IService<NotifySubscription> {

    /**
     * 累加用户对某模板的剩余订阅次数（一次性订阅机制）。
     * 行不存在则新建，存在则把 quota 累加，避免业务层先查后写的竞态。
     *
     * @param userId 用户 ID
     * @param request 模板 ID + 本次新增条数
     * @return 当前余额
     */
    SubscribeVO subscribe(long userId, SubscribeRequest request);
}
