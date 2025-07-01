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
     * 订单服务 给 设备 发送开始充电的 指令
     */
    public static final String START_CHARGING_COMMAND = "start_charging";
}
