package cn.tedu.charging.cost.dao.repository;

import cn.tedu.charging.cost.pojo.po.CostRulePO;

import java.util.List;

public interface CostRuleCacheRepository {

    List<CostRulePO> getCostRuleListByStationId(Integer stationId);

    void saveCostRule(Integer stationId, List<CostRulePO> costRulePOList);
}
