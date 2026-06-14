package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 应用用户实体 —— 对应表 {@code app_user}（避免与 PostgreSQL 内置 {@code user} 关键字冲突）。
 *
 * <p>用户来源：微信小程序 jscode2session 取到的 openid 是业务身份的唯一标识；
 * unionid / nickname / avatar_url 在用户授权 wx.getUserProfile 后回填。
 *
 * <p>这是所有业务表（campus / klass / schedule / notify_subscription）的隔离主体：
 * 每个用户拥有独立的校区、班级、课表与订阅配额。
 */
@Data
@TableName("app_user")
public class User {

    /** 主键，BIGSERIAL 自增。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 微信小程序用户唯一标识，对当前 appid 稳定，不变。登录时按 openid 查/建用户。 */
    private String openid;

    /** 微信开放平台联合 ID，跨同主体 App / 公众号 / 小程序共享；未配置开放平台时为空。 */
    private String unionid;

    /** 用户昵称（来自 wx.getUserProfile，新用户首次登录可由前端传入）。 */
    private String nickname;

    /** 头像 URL（微信返回的临时地址，URL 域名可能变化，建议前端再上传到自家 CDN）。 */
    @TableField("avatar_url")
    private String avatarUrl;

    /** 手机号；当前未启用授权流程，仅留字段位。 */
    private String phone;

    /** 用户创建时间（数据库 NOW() 默认值）。 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 用户更新时间（数据库 NOW() 默认值，应用层不主动维护）。 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
