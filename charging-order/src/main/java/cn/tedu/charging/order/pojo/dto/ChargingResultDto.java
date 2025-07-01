package cn.tedu.charging.order.pojo.dto;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 设备 给 订单服务  发送 开始充电结果 的 数据传输对象
 * Dto 数据传输对象
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ChargingResultDto {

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
     * 设备返回的开始充电结果
     * 开始成功
     * 开始失败
     */
    String result;

}
