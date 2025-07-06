package cn.tedu.charging.cost.service;

import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;

public interface CostService {
    ChargingProcessVO calculateCost(ChargingProcessParam chargingProcessParam);
}
