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

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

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

    @Select("SELECT COUNT(*) FROM schedule WHERE user_id = #{userId} AND course_date BETWEEN #{start} AND #{end}")
    int countByUserAndDateRange(@Param("userId") long userId,
                                @Param("start") LocalDate start,
                                @Param("end") LocalDate end);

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
