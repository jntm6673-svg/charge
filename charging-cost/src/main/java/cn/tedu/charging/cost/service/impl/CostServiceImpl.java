package cn.tedu.charging.cost.service.impl;

import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.cost.dao.repository.CostRuleRepository;
import cn.tedu.charging.cost.pojo.po.CostRulePO;
import cn.tedu.charging.cost.service.CostService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.List;

@Slf4j
@Service
public class CostServiceImpl implements CostService {
    @Override
    public ChargingProcessVO calculateCost(ChargingProcessParam chargingProcessParam) {
        log.debug("CostService计算价格-入参:{}",chargingProcessParam);
        //当前设备同步的充电度数
        Float currentChargingCapacity = chargingProcessParam.getChargingCapacity();
        //获取当前充电站id
        Integer stationId = chargingProcessParam.getStationId();
        //获取枪类型
        Integer gunType = chargingProcessParam.getGunType();
        //获取当前时间
        Integer currentHour = getCurrentHour();

        //通过当前时间和充电站id和枪类型 匹配一个计价规则
        log.debug("通过当前时间:{},充电站id:{},枪类型:{} 匹配一个计价规则",currentHour,stationId,gunType);
        CostRulePO matchCostRule = getMatchCostRule(stationId, currentHour, gunType);
        log.debug("通过当前时间:{},充电站id:{},枪类型:{} 匹配到的计价规则:{}",currentHour,stationId,gunType,matchCostRule);
        if (matchCostRule != null) {
            //获取匹配的计价规则的每度电的价格
            BigDecimal powerFee = matchCostRule.getPowerFee();

            log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{}",currentChargingCapacity,powerFee);
            //计算价格 充电度数 * 每度电价格
            BigDecimal bigDecimal = calculateCost(currentChargingCapacity, powerFee);
            log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{},计算价格结果:{}",currentChargingCapacity,powerFee,bigDecimal);
        }else {
            //没有匹配到计价规则 直接返回
            log.debug("通过当前时间:{},充电站id:{},枪类型:{} 没有计价规则！！！系统告警 没有计价规则，无法计算用户的花费",currentHour,stationId,gunType);
            return null;
        }
        ChargingProcessVO chargingProcessVO = new ChargingProcessVO();
        chargingProcessVO.setOrderNo(chargingProcessParam.getOrderNo());
        //todo 思考如何计算价格
        log.debug("CostService计算价格-出参:{}",chargingProcessVO);
        return chargingProcessVO;
    }


    /**
     * 计算价格 每度电的价格 * 度数
     * @param chargingCapacity
     * @param powerFee
     * @return
     */
    private BigDecimal calculateCost(Float chargingCapacity, BigDecimal powerFee) {
        //multiply 乘法计算  add 加法计算 subtract 减法计算 divide 除法计算  BigDecimal 方便进行计算
        return powerFee.multiply(new BigDecimal(chargingCapacity));
    }


    @Autowired
    private CostRuleRepository costRuleRepository;

    /**
     * 通过当前时间和充电站id匹配一个计价规则
     * @param stationId
     * @param currentHour
     * @param gunType
     * @return
     */
    private CostRulePO getMatchCostRule(Integer stationId, Integer currentHour, Integer gunType) {
        log.debug("通过场站id:{}查询计价规则列表",stationId);
        List<CostRulePO> costRulePOList = costRuleRepository.getCostRuleListByStationId(stationId);
        log.debug("通过场站id:{}查询计价规则列表:{}",stationId,costRulePOList);
        //遍历列表 匹配到一个计价规则
        for (CostRulePO costRulePO : costRulePOList) {
            //获取开始时间
            Integer startTime = costRulePO.getStartTime();
            //获取结束时间
            Integer endTime = costRulePO.getEndTime();
            //获取枪类型
            Integer ruleGunType = costRulePO.getGunType();
            //判断枪类型是否一致
            if (gunType.equals(ruleGunType) &&
                    currentHour >= startTime && currentHour < endTime){
                //匹配时间
                //当前时间 20:19 小时  20
                //一个计价规则时间范围 20 -- 22  22 -- 24
                //开始时间匹配失败 20 > 20 && 20 < 22
                //修改为  20 >= 20 && 20 < 22 开始时间匹配成功

                //当前时间 22
                //一个计价规则时间范围 20 -- 22  22 -- 24
                //结束时间匹配失败 22 > 20 && 22 < 22
                //修改为  22 >= 20 && 22 <= 22 开始时间匹配成功

                //22 >= 20 && 22 <= 22 有问题
                //22 >= 20 && 22 < 22  或者   22 > 20 && 22 <= 22
                //取左 还是 取右 选一个就好
                return costRulePO;
            }
        }

       return null;
    }

    /**
     * 获取当前时间 小时 当前时间 19:59 获取到小时 19
     * 通过时间来匹配计价规则
     * @return
     */
    private Integer getCurrentHour() {
        //Calendar 日历 时间的API java.util
        Calendar calendar = Calendar.getInstance();
        //return calendar.get(Calendar.HOUR_OF_DAY);

        //推荐使用 java.time包下的时间api   不推荐 Date
        int hour = LocalDateTime.now().getHour();
        return hour;
    }
}
