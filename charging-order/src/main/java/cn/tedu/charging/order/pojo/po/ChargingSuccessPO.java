package cn.tedu.charging.order.pojo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 成功订单持久化对象
 */
@Data
@TableName("charging_bill_succes")
public class ChargingSuccessPO {

    @TableId(type = IdType.AUTO)
    Integer id;

    String billId;

    Integer gunId;

    /**
     * 订单状态
     */
    Integer billStatus;
}
