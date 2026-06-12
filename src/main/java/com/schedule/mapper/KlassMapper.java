package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.Klass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KlassMapper extends BaseMapper<Klass> {

    @Select("""
        SELECT k.id, k.name, k.campus_id AS campusId, c.name AS campusName,
               k.fee_mode AS feeMode, k.fee_amount AS feeAmount, k.color_tag AS colorTag
        FROM klass k JOIN campus c ON c.id = k.campus_id
        WHERE k.user_id = #{userId}
        ORDER BY k.id
        """)
    List<KlassJoinRow> selectListWithCampus(@Param("userId") long userId);

    @Select("""
        SELECT k.id, k.name, k.campus_id AS campusId, c.name AS campusName,
               k.fee_mode AS feeMode, k.fee_amount AS feeAmount, k.color_tag AS colorTag
        FROM klass k JOIN campus c ON c.id = k.campus_id
        WHERE k.id = #{id} AND k.user_id = #{userId}
        """)
    KlassJoinRow selectOneWithCampus(@Param("userId") long userId, @Param("id") long id);

    record KlassJoinRow(
        long id,
        String name,
        long campusId,
        String campusName,
        String feeMode,
        java.math.BigDecimal feeAmount,
        String colorTag
    ) {}
}
