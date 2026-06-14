package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.Campus;
import org.apache.ibatis.annotations.Mapper;

/**
 * {@link Campus} 校区表 Mapper。
 *
 * <p>当前只用 BaseMapper：按 user_id + name 唯一约束查找、按 user_id 列出、
 * 删除前由 Service 校验是否仍有班级挂在该校区下。
 */
@Mapper
public interface CampusMapper extends BaseMapper<Campus> {
}
