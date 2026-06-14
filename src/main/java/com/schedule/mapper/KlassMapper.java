package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.Klass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * {@link Klass} 班级表 Mapper。
 *
 * <p>除 BaseMapper 提供的基础 CRUD 外，定制了两个 join 查询：班级 + 所属校区名一次性返回，
 * 用于列表和详情页避免 N+1。
 */
@Mapper
public interface KlassMapper extends BaseMapper<Klass> {

    /**
     * 列出用户全部班级，附带校区名（避免 Controller / VO 装配时多次查 campus）。
     *
     * @param userId 用户 ID
     * @return 班级 + 校区聚合行，按 id 升序
     */
    @Select("""
        SELECT k.id, k.name, k.campus_id AS campusId, c.name AS campusName,
               k.fee_mode AS feeMode, k.fee_amount AS feeAmount, k.color_tag AS colorTag
        FROM klass k JOIN campus c ON c.id = k.campus_id
        WHERE k.user_id = #{userId}
        ORDER BY k.id
        """)
    List<KlassJoinRow> selectListWithCampus(@Param("userId") long userId);

    /**
     * 查询某个班级的详情，带校区名。
     *
     * @param userId 用户 ID（用于权限隔离）
     * @param id 班级 ID
     * @return 命中行；未命中返回 null
     */
    @Select("""
        SELECT k.id, k.name, k.campus_id AS campusId, c.name AS campusName,
               k.fee_mode AS feeMode, k.fee_amount AS feeAmount, k.color_tag AS colorTag
        FROM klass k JOIN campus c ON c.id = k.campus_id
        WHERE k.id = #{id} AND k.user_id = #{userId}
        """)
    KlassJoinRow selectOneWithCampus(@Param("userId") long userId, @Param("id") long id);

    /**
     * 班级 + 校区 join 后的结果行（自定义记录类型，不映射回 Klass 实体）。
     */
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
