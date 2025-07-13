package cn.tedu.charging.order.common;

/**
 * 常量类
 */
public class MqttConstants {

    /**
     * 订单服务 给 设备 发送开始充电指令的 topic
     */
    public static final String TOPIC_CHARGING_START = "/topic/charging/start/";

    /**
     * 设备 给订单 发送 开始充电结果的 topic
     */

    public static final String TOPIC_CHARGING_RESULT = "/topic/charging/result";

    /**
     * 设备 给订单 发送 充电进度的 topic
     */
    public static final String TOPIC_CHARGING_PROGRESS = "/topic/charging/progress";

    /**
     * 订单服务 给 设备 发送开始充电的 指令
     */
    public static final String START_CHARGING_COMMAND = "start_charging";

    /**
     * 设备 给 订单服务 返回的开始充电结果 开始充电成功
     */
    public static final String CHARGING_RESULT_SUCCESS = "start_success";

    /**
     * 设备 给 订单服务 返回的开始充电结果 充电失败
     */
    public static final String CHARGING_RESULT_FAIL = "start_fail";

    /**
     * 订单状态 充电中 1
     */
    public static final Integer ORDER_STATUS_CHARGING_PROCESS = 1 ;

    /**
     * 订单状态 异常结束 3
     */
    public static final Integer ORDER_STATUS_EXCEPTION_END = 3 ;
}
