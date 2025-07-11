package cn.tedu.charging.order.pojo.dto;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 设备 给 订单服务  发送 充电进度 的 数据传输对象
 * Dto 数据传输对象
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ChargingProcessDto {

    /**
     * 订单编号
     */
    String orderNo;

    /**
     * 站id
     */
    Integer stationId;

    /**
     * 桩id
     */
    Integer pileId;

    /**
     * 枪id
     */
    Integer gunId;

    /**
     * 充电进度
     */
    Float chargingCapacity;

    /**
     * 枪类型
     */
    Integer gunType;

    /*
     *  用户id
     */
    Integer userId;

}
