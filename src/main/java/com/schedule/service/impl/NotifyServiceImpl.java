package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.SubscribeRequest;
import com.schedule.entity.NotifySubscription;
import com.schedule.mapper.NotifySubscriptionMapper;
import com.schedule.service.NotifyService;
import com.schedule.vo.SubscribeVO;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotifyServiceImpl
    extends ServiceImpl<NotifySubscriptionMapper, NotifySubscription>
    implements NotifyService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubscribeVO subscribe(long userId, SubscribeRequest request) {
        baseMapper.upsertQuota(userId, request.getTemplateId(), request.getQuota());
        NotifySubscription row = getOne(Wrappers.<NotifySubscription>lambdaQuery()
            .eq(NotifySubscription::getUserId, userId)
            .eq(NotifySubscription::getTemplateId, request.getTemplateId()), false);
        int quota = row == null || row.getQuota() == null ? 0 : row.getQuota();
        return new SubscribeVO(request.getTemplateId(), quota);
    }

    /**
     * 课表前一晚消息提醒：扫描即将到课的订阅配额并触发微信小程序订阅消息。
     * TODO: 接入微信 subscribeMessage.send，按 quota 扣减并发消息；当前空实现仅占位。
     */
    @Scheduled(cron = "0 * * * * *")
    public void scanAndSend() {
        // TODO: 实现真实的扫描+发送逻辑。
    }
}
