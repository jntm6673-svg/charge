import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class TimeDurationDemo {


    /**
     * 计算两个时间点之间的时间间隔
     *
     * @param startDateTime 起始时间
     * @param endDateTime   结束时间
     * @return 时间间隔（秒）
     */
    public static void calculateDurationInSeconds(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        // 使用 Duration 计算两个时间点之间的时间间隔
        Duration duration = Duration.between(startDateTime, endDateTime);

//        // 1
//        long hours = duration.toHours();
//        System.out.println( hours);
//        // 90
//        long minutes = duration.toMinutes();
//        System.out.println(minutes);
//        //5400
//        // 获取时间间隔的总秒数
//        long seconds = duration.getSeconds();
//        System.out.println(seconds);

        // 20:00  21:30   1个半小时
        // 1  小时 90 分钟  5400 秒 错误的
        // 1  小时 30 分钟  0 秒 正确的


        long seconds = duration.getSeconds();
        long hour = seconds / 3600;//每小时3600秒
        long minute = seconds % 3600 / 60; //每分钟60秒
        long second = seconds % 60; //剩余秒

        System.out.println(hour + ":" + minute + ":" + second);



    }

    public static void main(String[] args) {
        // 定义起始时间
        LocalDateTime startDateTime = LocalDateTime.of(2025, 7, 18, 20, 0, 0);
        // 定义结束时间
        LocalDateTime endDateTime = LocalDateTime.of(2025, 7, 18, 21, 30, 0);
        // 计算时间间隔
       calculateDurationInSeconds(startDateTime, endDateTime);
        // 输出时间间隔
        //System.out.println("时间间隔（秒）: " + durationInSeconds);
    }
}
