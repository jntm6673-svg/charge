package cn.tedu.charging.common.pojo.vo;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * 订单服务调用计价服务计算价格的出参
 *
 * 出参 用户更关心什么 接口就尽量返回什么
 * @Author: goodman
 * @Date: 2025/5/15 21:00
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChargingProcessVO {

    /**
     * 订单编号
     */
    String orderNo;

    /**
     * 总金额
     */
    BigDecimal totalCost;

    /**
     * 总度数
     */
    Float totalCapacity;

    /**
     * 总时间
     */
    //Long totalTime;

    /**
     * 小时
     */
    Integer hours;

    /**
     *  分钟
     */
    Integer minutes;

    /**
     * 秒
     */
    Integer seconds;
}