package cn.tedu.charging.order.dao.repository;

import cn.tedu.charging.order.pojo.po.ChargingFailPO;
import cn.tedu.charging.order.pojo.po.ChargingSuccessPO;

public interface ChargingBillRepository {
    Integer saveSuccessOrder(ChargingSuccessPO chargingSuccessPO);

    Integer saveFailOrder(ChargingFailPO chargingFailPO);

    ChargingSuccessPO getSuccessOrderByOrderId(String orderNo);

    ChargingFailPO getFailOrderByOrderId(String orderNo);

    Integer updateOrderStatusFromChargingToExceptionEnd(String orderNo);
}
