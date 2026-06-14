package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * {@link Schedule} 课表 Mapper：承载课表本身 + 跨表聚合（班级、校区、收费）查询。
 *
 * <p>多个查询都做了 join 并返回扁平的 record 类型，避免在 Service 层再次反查 klass/campus。
 * 收费查询使用 PostgreSQL 的 {@code EXTRACT(EPOCH FROM ...)} 计算分钟差。
 */
@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    /**
     * 按日期范围列出某用户的课表，附带班级 / 校区名 / 颜色，用于日历视图。
     */
    @Select("""
        SELECT s.id, s.course_date AS courseDate, s.start_time AS startTime, s.end_time AS endTime,
               s.klass_id AS klassId, k.name AS klassName,
               k.campus_id AS campusId, c.name AS campusName,
               k.color_tag AS colorTag, s.note, s.source
        FROM schedule s
        JOIN klass k ON k.id = s.klass_id
        JOIN campus c ON c.id = k.campus_id
        WHERE s.user_id = #{userId} AND s.course_date BETWEEN #{start} AND #{end}
        ORDER BY s.course_date, s.start_time, s.id
        """)
    List<ScheduleJoinRow> selectByUserAndDateRange(@Param("userId") long userId,
                                                   @Param("start") LocalDate start,
                                                   @Param("end") LocalDate end);

    /**
     * 单条课表详情 + 班级 / 校区名，用于详情页或编辑前回显。
     */
    @Select("""
        SELECT s.id, s.course_date AS courseDate, s.start_time AS startTime, s.end_time AS endTime,
               s.klass_id AS klassId, k.name AS klassName,
               k.campus_id AS campusId, c.name AS campusName,
               k.color_tag AS colorTag, s.note, s.source
        FROM schedule s
        JOIN klass k ON k.id = s.klass_id
        JOIN campus c ON c.id = k.campus_id
        WHERE s.user_id = #{userId} AND s.id = #{id}
        """)
    ScheduleJoinRow selectOneWithJoin(@Param("userId") long userId, @Param("id") long id);

    /**
     * 收费明细行：除了基本信息，附带计费模式 / 单价 / 分钟数（用 PostgreSQL 时间差 EXTRACT 计算）。
     * Service 层再按 PER_SESSION / PER_HOUR 计算最终费用。
     */
    @Select("""
        SELECT s.id AS scheduleId, s.course_date AS courseDate,
               s.start_time AS startTime, s.end_time AS endTime,
               k.id AS klassId, k.name AS klassName,
               c.id AS campusId, c.name AS campusName,
               k.fee_mode AS feeMode, k.fee_amount AS feeAmount,
               EXTRACT(EPOCH FROM (s.end_time - s.start_time)) / 60 AS minutes
        FROM schedule s
        JOIN klass k ON k.id = s.klass_id
        JOIN campus c ON c.id = k.campus_id
        WHERE s.user_id = #{userId} AND s.course_date BETWEEN #{start} AND #{end}
        ORDER BY s.course_date, s.start_time
        """)
    List<FeeRow> selectFeeRows(@Param("userId") long userId,
                               @Param("start") LocalDate start,
                               @Param("end") LocalDate end);

    /**
     * 历史课表行（用于"已上完"统计），不带计费信息。
     */
    @Select("""
        SELECT s.id AS scheduleId, s.course_date AS courseDate,
               s.start_time AS startTime, s.end_time AS endTime,
               k.id AS klassId, k.name AS klassName,
               c.id AS campusId, c.name AS campusName
        FROM schedule s
        JOIN klass k ON k.id = s.klass_id
        JOIN campus c ON c.id = k.campus_id
        WHERE s.user_id = #{userId} AND s.course_date BETWEEN #{start} AND #{end}
        ORDER BY s.course_date, s.start_time
        """)
    List<HistoryRow> selectHistoryRows(@Param("userId") long userId,
                                       @Param("start") LocalDate start,
                                       @Param("end") LocalDate end);

    /**
     * 计数：某用户日期范围内的课表数量（用于摘要统计）。
     */
    @Select("SELECT COUNT(*) FROM schedule WHERE user_id = #{userId} AND course_date BETWEEN #{start} AND #{end}")
    int countByUserAndDateRange(@Param("userId") long userId,
                                @Param("start") LocalDate start,
                                @Param("end") LocalDate end);

    /** 课表 + 班级 + 校区 join 行（日历视图用）。 */
    record ScheduleJoinRow(
        long id,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        long klassId,
        String klassName,
        long campusId,
        String campusName,
        String colorTag,
        String note,
        String source
    ) {}

    /** 收费明细行（含计费模式 / 单价 / 分钟数）。 */
    record FeeRow(
        long scheduleId,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        long klassId,
        String klassName,
        long campusId,
        String campusName,
        String feeMode,
        BigDecimal feeAmount,
        BigDecimal minutes
    ) {}

    /** 历史课表行（不含计费）。 */
    record HistoryRow(
        long scheduleId,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        long klassId,
        String klassName,
        long campusId,
        String campusName
    ) {}
}
