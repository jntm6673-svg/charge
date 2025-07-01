package cn.tedu.charging.order.dao.repository.impl;



import cn.tedu.charging.order.dao.mapper.ChargingFailMapper;
import cn.tedu.charging.order.dao.mapper.ChargingSuccessMapper;
import cn.tedu.charging.order.dao.repository.ChargingBillRepository;
import cn.tedu.charging.order.pojo.po.ChargingFailPO;
import cn.tedu.charging.order.pojo.po.ChargingSuccessPO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class ChargingBillRepositoryImpl implements ChargingBillRepository {

    @Autowired
    private ChargingSuccessMapper chargingSuccessMapper;

    @Autowired
    private ChargingFailMapper chargingFailMapper;

    @Override
    public Integer saveSuccessOrder(ChargingSuccessPO chargingSuccessPO) {
        return chargingSuccessMapper.insert(chargingSuccessPO);
    }

    @Override
    public Integer saveFailOrder(ChargingFailPO chargingFailPO) {
        return chargingFailMapper.insert(chargingFailPO);
    }
}
