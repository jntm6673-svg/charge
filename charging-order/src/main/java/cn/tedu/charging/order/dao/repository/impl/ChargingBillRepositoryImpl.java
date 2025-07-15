package cn.tedu.charging.order.dao.repository.impl;



import cn.tedu.charging.order.common.MqttConstants;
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

    /**
     * 订单状态是充电中的 修改为 充电结束异常
     * @param orderNo
     * @return
     */
    @Override
    public Integer updateOrderStatusFromChargingToExceptionEnd(String orderNo) {
        //update set bill_status = 异常结束 where bill_id = 订单号 and bill_status = 充电中

        //queryWrapper 更新的条件  where bill_id = orderNo and bill_status = 1
        QueryWrapper<ChargingSuccessPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("bill_id",orderNo);
        queryWrapper.eq("bill_status", MqttConstants.ORDER_STATUS_CHARGING_PROCESS);

        //ChargingSuccessPO 表示更新的内容 set bill_status = 3
        ChargingSuccessPO chargingSuccessPO = new ChargingSuccessPO();
        chargingSuccessPO.setBillStatus(MqttConstants.ORDER_STATUS_EXCEPTION_END);
        //plus 更新方法 update chargingSuccessPO 更新的目标 queryWrapper 更新的条件
        //rows 1 表示更新成功 订单的状态 为充电中 成功的更新为 充电结束异常
        //rows 0 表示更新失败 订单的状态 不是充电中 是充电完成  无需更新为 充电结束异常
        int rows = chargingSuccessMapper.update(chargingSuccessPO, queryWrapper);
        return rows;
    }
}
