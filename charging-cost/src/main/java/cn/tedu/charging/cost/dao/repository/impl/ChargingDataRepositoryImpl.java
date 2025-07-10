package cn.tedu.charging.cost.dao.repository.impl;


import cn.tedu.charging.cost.dao.repository.ChargingDataRepository;
import cn.tedu.charging.cost.pojo.ChargingData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
public class ChargingDataRepositoryImpl implements ChargingDataRepository {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void saveChargingData(String orderNo,ChargingData chargingData) {
        ValueOperations<String,ChargingData> valueOperations = redisTemplate.opsForValue();
        String key = "CHARGING_DATA_" + orderNo;
        //保存数据 set 方法
        valueOperations.set(key,chargingData);
    }

    @Override
    public ChargingData getChargingDataByOrderId(String orderNo) {
        //opsForValue 操作字符串类型
        ValueOperations<String,ChargingData> valueOperations = redisTemplate.opsForValue();
        //定义key CHARGING_DATA_订单号
        String key = "CHARGING_DATA_" + orderNo;
        //get 通过key获取充电数据
        return valueOperations.get(key);
    }
}
