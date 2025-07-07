package cn.tedu.charging.cost.pojo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 计价规则PO
 * 和 charging_cost_rule 表 做映射
 */
@Data
@TableName("charging_cost_rule")
public class CostRulePO {

    @TableId(type = IdType.AUTO)
    Integer id;

    /**
     * 站点id
     */
    Integer stationId;

    /**
     * 枪类型
     * 1：快充  2：慢充 电费不一样
     */
    Integer gunType;

    /**
     * 名称
     */
    String name;

    /**
     * 开始时间
     */
    Integer startTime;

    /**
     * 结束时间
     */
    Integer endTime;

    /**
     *
     * 电费
     * BigDecimal java提供的工具类 更加方便的进行计算
     */
    BigDecimal powerFee;

    /**
     * 服务费
     */
    BigDecimal serviceFee;

}
