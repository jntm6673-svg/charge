package cn.tedu.charging.cost.service.impl;

import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.cost.dao.repository.CostRuleRepository;
import cn.tedu.charging.cost.pojo.ChargingData;
import cn.tedu.charging.cost.pojo.po.CostRulePO;
import cn.tedu.charging.cost.service.CostService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CostServiceImpl implements CostService {

    /**
     * 本地缓存充电数据
     * key 订单号
     * value 充电数据
     */
    private Map<String, ChargingData> localChargingDataMap = new HashMap<>();

    /**
     * 通过订单号获取充电数据
     * @param chargingProcessParam
     * @return
     */
    private  ChargingData getChargingData(ChargingProcessParam chargingProcessParam,BigDecimal powerFee){
        //通过订单号从map中获取对应的充电数据
        String orderNo = chargingProcessParam.getOrderNo();
        ChargingData chargingData = localChargingDataMap.get(orderNo);
        if (chargingData == null) {
            //通过订单号从map中获取对应的充电数据 如果充电数据为空 表示当前订单号 第一次同步充电数据
            //初始化充电数据
            chargingData = new ChargingData();
            //设置订单号
            chargingData.setOrderNo(orderNo);
            //记录开始时间
            chargingData.setChargingStartTime(System.currentTimeMillis());
            //把充电数据保存到map中 为下次计算做准备
            //设置同步次数为 1 记录同步次数 为下次计算做准备
            chargingData.setSyncCount(1);


            //获取当前充电度数
            Float chargingCapacity = chargingProcessParam.getChargingCapacity();
            //记录 充电度数
            chargingData.setTotalChargingCapacity(chargingCapacity);
            //计算当前花费 当前同步度数 * 每度电的价格
            BigDecimal currentCost = calculateCost(chargingCapacity, powerFee);
            //记录 总花费
            chargingData.setTotalCost(currentCost);
            localChargingDataMap.put(orderNo,chargingData);
            return chargingData;
        }else {
            //获取充电数据 不是第一次同步充电数据
            //计算当前花费 并且保存 充电数据  为下一次计算做准备
            //保存充电度数 到 充电数据  为下一次计算做准备
            //获取上次的同步次数
            Integer syncCount = chargingData.getSyncCount();
            //计算同步次数 通过次数等于 上次的同步次数 + 1
            syncCount = syncCount + 1;
            //设置同步次数到充电数据
            chargingData.setSyncCount(syncCount);


            //获取实际充电度数 包含关系 本次减去上次
            //次数 度数 实际充电度数
            // 1    2     2
            // 2    4     4 - 2 = 2
            //获取当前 设备同步的度数
            Float currentChargingCapacity = chargingProcessParam.getChargingCapacity();
            //充电数据保存的充电度数 上次的度数
            Float totalChargingCapacity = chargingData.getTotalChargingCapacity();
            //计算实际同步的度数  当前同步的度数 - 上一次同步的度数
            Float realChargingCapacity = currentChargingCapacity - totalChargingCapacity;

            //记录 充电度数 因为采用的是包含关系 只需记录 参数的充电度数
            chargingData.setTotalChargingCapacity(currentChargingCapacity);

            //计算本次的花费 实际充电度数 * 每度电的价格
            BigDecimal currentCost = calculateCost(realChargingCapacity, powerFee);
            //上次的花费
            BigDecimal lastCost = chargingData.getTotalCost();
            //计算总花费 上次的花费 + 本次的花费
            BigDecimal totalCost = lastCost.add(currentCost);
            chargingData.setTotalCost(totalCost);
            //保存充电数据到map
            localChargingDataMap.put(orderNo,chargingData);
            return chargingData;
        }
    }



    @Override
    public ChargingProcessVO calculateCost(ChargingProcessParam chargingProcessParam) {
        log.debug("CostService计算价格-入参:{}",chargingProcessParam);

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
            log.debug("获取充电数据，入参:{},当前计价规则的每度电的价格:{}",chargingProcessParam,powerFee);
            ChargingData chargingData = getChargingData(chargingProcessParam, powerFee);
            log.debug("获取充电数据，入参:{},当前计价规则的每度电的价格:{},出参:{}",chargingProcessParam,powerFee,chargingData);

            //log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{}",currentChargingCapacity,powerFee);
            //计算价格 充电度数 * 每度电价格
            //BigDecimal bigDecimal = calculateCost(currentChargingCapacity, powerFee);
            //log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{},计算价格结果:{}",currentChargingCapacity,powerFee,bigDecimal);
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
