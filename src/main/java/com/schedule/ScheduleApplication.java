package com.schedule;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用启动类。
 *
 * <p>关键开关：
 * <ul>
 *   <li>{@link EnableScheduling} —— 启用 {@code @Scheduled} 定时任务，
 *       目前由 {@code NotifyServiceImpl#scanAndSend()} 在每日 20:00 触发订阅消息发送。</li>
 *   <li>{@link MapperScan} —— 指定 MyBatis-Plus Mapper 包，避免每个 Mapper 都写 {@code @MapperScan}。
 *       与 {@code .claude/rules/java-backend-mybatis-plus.md} 的强约束对齐。</li>
 * </ul>
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.schedule.mapper")
public class ScheduleApplication {

    /** 标准 Spring Boot 启动入口；命令行参数原样透传。 */
    public static void main(String[] args) {
        SpringApplication.run(ScheduleApplication.class, args);
    }
}
