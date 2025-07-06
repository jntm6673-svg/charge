package cn.tedu.charging.cost.service.impl;

import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.cost.service.CostService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CostServiceImpl implements CostService {
    @Override
    public ChargingProcessVO calculateCost(ChargingProcessParam chargingProcessParam) {
        log.debug("CostService计算价格-入参:{}",chargingProcessParam);
        ChargingProcessVO chargingProcessVO = new ChargingProcessVO();
        chargingProcessVO.setOrderNo(chargingProcessParam.getOrderNo());
        //todo 思考如何计算价格
        log.debug("CostService计算价格-出参:{}",chargingProcessVO);
        return chargingProcessVO;
    }
}
