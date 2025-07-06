package cn.tedu.charging.common.pojo.param;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 订单服务 调用 计价服务 进行价格的计算
 * 充电进度参数
 * 计算价格 缺少哪个参数 你的计算价格业务无法正常完成
 * 计算价格 充电度数缺失 是无法计算价格的 ，充电度数 就是 核心的入参
 * @Author: goodman
 * @Date: 2025/5/15 21:01
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChargingProcessParam {

    /**
     * 订单信息 订单编号
     */
    String orderNo;

    /**
     * 设备信息 充电度数
     */
    Float chargingCapacity;

    /**
     * 设备信息 站id
     */
    Integer stationId;

    /**
     * 设备信息 桩id
     */
    Integer pileId;

    /**
     * 设备信息 枪id
     */
    Integer gunId;

    /**
     * 设备信息 枪类型
     * 1：快充  2：慢充
     */
    Integer gunType;

    /**
     * 用户信息 用户id
     * 业务扩展 可能用户不同价格不同 普通用户和VIP用户
     */
    Integer userId;

}