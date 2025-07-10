package cn.tedu.charging.cost.dao.repository;

import cn.tedu.charging.cost.pojo.ChargingData;

public interface ChargingDataRepository {

    void saveChargingData(String orderNo,ChargingData chargingData);

    ChargingData getChargingDataByOrderId(String orderId);

}
