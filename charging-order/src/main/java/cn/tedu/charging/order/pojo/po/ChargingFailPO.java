package cn.tedu.charging.order.pojo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 失败订单持久化对象
 */
@Data
@TableName("charging_bill_fail")
public class ChargingFailPO {

    @TableId(type = IdType.AUTO)
    Integer id;

    String billId;

    Integer gunId;

    /**
     * 失败原因
     */
    String failDesc;
}
