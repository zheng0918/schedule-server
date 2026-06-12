package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.NotifySubscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NotifySubscriptionMapper extends BaseMapper<NotifySubscription> {

    @Update("""
        INSERT INTO notify_subscription(user_id, template_id, quota)
        VALUES (#{userId}, #{templateId}, #{quota})
        ON CONFLICT (user_id, template_id)
        DO UPDATE SET quota = notify_subscription.quota + EXCLUDED.quota, updated_at = NOW()
        """)
    int upsertQuota(@Param("userId") long userId,
                    @Param("templateId") String templateId,
                    @Param("quota") int quota);
}
