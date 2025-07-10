package cn.tedu.charging.cost.dao.repository.impl;

import cn.tedu.charging.cost.dao.repository.CostRuleCacheRepository;
import cn.tedu.charging.cost.pojo.po.CostRulePO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class CostRuleCacheRepositoryImpl implements CostRuleCacheRepository {


    @Autowired
    private RedisTemplate redisTemplate;

    private String COST_RULE_KEY = "COST_RULE_";

    @Override
    public List<CostRulePO> getCostRuleListByStationId(Integer stationId) {
        ValueOperations<String,List<CostRulePO>> valueOperations = redisTemplate.opsForValue();
        String key = COST_RULE_KEY + stationId;
        return valueOperations.get(key);
    }

    @Override
    public void saveCostRule(Integer stationId, List<CostRulePO> costRulePOList) {
        ValueOperations<String,List<CostRulePO>> valueOperations = redisTemplate.opsForValue();
        String key = COST_RULE_KEY + stationId;
        valueOperations.set(key,costRulePOList);
    }
}
