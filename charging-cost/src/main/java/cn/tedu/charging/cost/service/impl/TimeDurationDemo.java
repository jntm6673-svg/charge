package cn.tedu.charging.cost.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 时间间隔计算示例
 */
public class TimeDurationDemo {
    /**
     * 计算两个时间点之间的时间间隔
     * 
     * @param startDateTime 起始时间
     * @param endDateTime   结束时间
     * @return 时间间隔（秒）
     */
    public static long calculateDurationInSeconds(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        // 使用 Duration 计算两个时间点之间的时间间隔
        Duration duration = Duration.between(startDateTime, endDateTime);
        // 获取时间间隔的总秒数
        return duration.getSeconds();
    }

    public static void main(String[] args) {
        // 定义起始时间
        LocalDateTime startDateTime = LocalDateTime.of(2025, 7, 18, 20, 0, 0);
        // 定义结束时间
        LocalDateTime endDateTime = LocalDateTime.of(2025, 7, 18, 21, 30, 0);
        // 计算时间间隔
        long durationInSeconds = calculateDurationInSeconds(startDateTime, endDateTime);
        // 输出时间间隔
        System.out.println("时间间隔（秒）: " + durationInSeconds);
    }
}