package cn.tedu.charging.order.pojo.dto;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 订单服务 给 设备 发送指令的数据传输对象
 * Dto 数据传输对象
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ChargingCommandDto {

    /**
     * 订单编号
     */
    String orderNo;

    /**
     * 桩id
     */
    Integer pileId;

    /**
     * 枪id
     */
    Integer gunId;

    /**
     * 充电指令
     */
    String command;

}
