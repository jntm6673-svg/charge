package cn.tedu.charging.order.pojo.dto;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 给小程序推送的消息对象
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class MessageDto<T> {

    /**
     * 消息类型
     * 2 余额不足
     * 3 充电进度
     * 1 设备温度的告警
     */
    Integer state;


    /**
     * 具体的消息内容
     */
    T data;
}
