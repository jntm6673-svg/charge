package cn.tedu.charging.order.pojo.po;


import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.math.BigDecimal;

/**
 * 订单进度的PO 用来和ES的进行映射
 *
 * @TableName("charging_bill_fail") 对象和表进行映射
 * @Document(indexName = "charging_process") 对象和ES的索引进行映射
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
@Document(indexName = "charging_process")
public class ChargingProcessPO {

    @Id
    Long id;

    /**
     * 订单号
     */
    String orderNo;

    /**
     * 用户id
     */
    Integer userId;

    /**
     * 车辆id
     */
    Integer vehicleId;

    /**
     * 充电站id
     */
    Integer stationId;

    /**
     * 充电枪id
     */
    Integer gunId;

    /**
     * 充电桩id
     */
    Integer pileId;

    /**
     * 充电量
     */
    Float chargingCapacity;

    /**
     * 总费用
     */
    BigDecimal totalCost;
}