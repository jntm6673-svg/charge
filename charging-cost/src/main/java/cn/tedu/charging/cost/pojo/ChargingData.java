package cn.tedu.charging.cost.pojo;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * 充电数据
 * 存储 每次设备同步的充电度数 基于度数计算价格
 *
 * 总时间
 *    结束充电时间 减去 开始充电时间 3个小时  22:00 - 19:00
 * 总花费
 *    每次充电的花费 累加  1.5 + 3 + 3 + 2.8 + 4.2 + 2.6 + 3.9
 * 总度数
 *    每次充电的度数 累加
 *      不包含 是每次度数 累加 1 + 2 + 2 + 2 + 3 + 2 +3
 *      包含 最后一次同步的度数  15
 *
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChargingData {

    /**
     * 订单号
     */
    String orderNo;

    /**
     * 测试用 同步次数
     */
    Integer syncCount;

    /**
     * 充电开始时间
     * 设备第一次同步充电进度的时候记录 开始充电时间
     * 什么时候开始同步数据 才算是真正的开始充电
     *
     * 总时间 结束充电时间 减去 开始充电时间 3个小时  22:00 - 19:00
     */
    Long chargingStartTime;

    /**
     * 总花费
     * 每次充电的花费 累加
     */
    BigDecimal totalCost;

    /**
     * 总充电度数
     * 包含 最后一次同步的度数
     */
    Float totalChargingCapacity;
}
