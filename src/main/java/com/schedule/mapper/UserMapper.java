package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * {@link User} 用户表 Mapper。
 *
 * <p>当前仅依赖 BaseMapper 提供的 CRUD 方法（按 openid 查找、insert、updateById 等），
 * 没有定制 SQL。后续如有按昵称模糊搜索、列出未活跃用户等需求再追加。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
