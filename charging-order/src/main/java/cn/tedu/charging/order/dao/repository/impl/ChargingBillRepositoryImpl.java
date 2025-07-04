package cn.tedu.charging.order.dao.repository.impl;



import cn.tedu.charging.order.dao.mapper.ChargingFailMapper;
import cn.tedu.charging.order.dao.mapper.ChargingSuccessMapper;
import cn.tedu.charging.order.dao.repository.ChargingBillRepository;
import cn.tedu.charging.order.pojo.po.ChargingFailPO;
import cn.tedu.charging.order.pojo.po.ChargingSuccessPO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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

    @Override
    public ChargingSuccessPO getSuccessOrderByOrderId(String orderNo) {
        QueryWrapper<ChargingSuccessPO> queryWrapper = new QueryWrapper<>();
        //where  bill_id = orderNo
        queryWrapper.eq("bill_id",orderNo);
        return chargingSuccessMapper.selectOne(queryWrapper);
    }

    @Override
    public ChargingFailPO getFailOrderByOrderId(String orderNo) {
        QueryWrapper<ChargingFailPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("bill_id",orderNo);
        return chargingFailMapper.selectOne(queryWrapper);
    }
}
