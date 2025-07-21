package cn.tedu.charging.cost.service.impl;

import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.cost.dao.repository.ChargingDataRepository;
import cn.tedu.charging.cost.dao.repository.CostRuleCacheRepository;
import cn.tedu.charging.cost.dao.repository.CostRuleRepository;
import cn.tedu.charging.cost.pojo.ChargingData;
import cn.tedu.charging.cost.pojo.po.CostRulePO;
import cn.tedu.charging.cost.service.CostService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
//业务层的代码 CostServiceImpl 和 具体操作Redis数据的代码 解耦
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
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
     * 从本地map获取 充电数据
     * @param orderNo
     * @return
     */
    private ChargingData getChargingDataFromLocalMap(String orderNo) {
       return localChargingDataMap.get(orderNo);
    }

    /**
     * 也能实现 不推荐
     */
    //@Autowired
    //private RedisTemplate redisTemplate;

    /**
     * 更推荐把Redis操作 交给 数据仓储层 Repository
     */
    @Autowired
    private ChargingDataRepository chargingDataRepository;

    /**
     * 从redis中获取充电数据
     * @param orderNo
     * @return
     */
    private ChargingData getChargingDataFromRedis(String orderNo) {
        //opsForValue 操作字符串类型
        //ValueOperations<String,ChargingData> valueOperations = redisTemplate.opsForValue();
        //定义key CHARGING_DATA_订单号
        //String key = "CHARGING_DATA_"+ orderNo;
        //get 通过key获取充电数据
        //return valueOperations.get(orderNo);
        log.debug("通过订单号查询从Redis查询充电数据,订单号:{}",orderNo);
        ChargingData chargingData = chargingDataRepository.getChargingDataByOrderId(orderNo);
        log.debug("通过订单号查询从Redis查询充电数据,订单号:{},充电数据:{}",orderNo,chargingData);
        return chargingData;
    }

    /**
     * 保存充电数据到redis中
     * @param orderNo
     * @param chargingData
     */
    private void saveChargingDataToRedis(String orderNo, ChargingData chargingData) {
        //ValueOperations<String,ChargingData> valueOperations = redisTemplate.opsForValue();
        //String key = "CHARGING_DATA_"+ orderNo;
        //保存数据 set 方法
        //valueOperations.set(key,chargingData);
        log.debug("保存充电数据到redis中,订单号:{},充电数据:{}",orderNo,chargingData);
        chargingDataRepository.saveChargingData(orderNo,chargingData);
        log.debug("保存充电数据到redis成功,订单号:{},充电数据:{}",orderNo,chargingData);
    }

    /**
     * 保存充电数据到map中
     * @param orderNo
     * @param chargingData
     */
    private void saveChargingDataToLocalMap(String orderNo, ChargingData chargingData) {
        localChargingDataMap.put(orderNo,chargingData);
    }

    /**
     * 通过订单号获取充电数据
     * @param chargingProcessParam
     * @return
     */
    private  ChargingData getChargingData(ChargingProcessParam chargingProcessParam,BigDecimal powerFee){
        //通过订单号从map中获取对应的充电数据
        String orderNo = chargingProcessParam.getOrderNo();
        //直接使用map get方法获取数据
        //ChargingData chargingData = localChargingDataMap.get(orderNo);
        //使用封装的方法 getChargingDataFromLocalMap 从本地map中获取充电数据
        //ChargingData chargingData = getChargingDataFromLocalMap(orderNo);
        //使用封装的方法 getChargingDataFromRedis 从redis中获取充电数据
        ChargingData chargingData = getChargingDataFromRedis(orderNo);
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

            //直接使用map put方法保存数据
            //localChargingDataMap.put(orderNo,chargingData);
            //使用封装的方法 saveChargingDataToLocalMap 保存充电数据到map中
            //saveChargingDataToLocalMap(orderNo,chargingData);
            //使用封装的方法 saveChargingDataToRedis 充电数据到redis中
            saveChargingDataToRedis(orderNo,chargingData);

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
            //直接使用map put方法保存数据
            //localChargingDataMap.put(orderNo,chargingData);
            //使用封装的方法 saveChargingDataToLocalMap 保存充电数据到map中
            //saveChargingDataToLocalMap(orderNo,chargingData);
            //使用封装的方法 saveChargingDataToRedis 充电数据到redis中
            saveChargingDataToRedis(orderNo,chargingData);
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

            //构建返回结果
            ChargingProcessVO chargingProcessVO = buildChargingProcessVO(chargingData);
            log.debug("CostService计算价格-出参:{}",chargingProcessVO);
            return chargingProcessVO;
            //log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{}",currentChargingCapacity,powerFee);
            //计算价格 充电度数 * 每度电价格
            //BigDecimal bigDecimal = calculateCost(currentChargingCapacity, powerFee);
            //log.debug("计算价格 当前设备同步的充电度数:{},当前计价规则的电费:{},计算价格结果:{}",currentChargingCapacity,powerFee,bigDecimal);
        }else {
            //没有匹配到计价规则 直接返回
            log.debug("通过当前时间:{},充电站id:{},枪类型:{} 没有计价规则！！！系统告警 没有计价规则，无法计算用户的花费",currentHour,stationId,gunType);
            return null;
        }
    }

    /**
     * 通过chargingData 创建 接口出参  ChargingProcessVO
     * @param chargingData
     * @return
     */

    private ChargingProcessVO buildChargingProcessVO(ChargingData chargingData) {
        //定义接口出参对象 ChargingProcessVO
        ChargingProcessVO chargingProcessVO = new ChargingProcessVO();
        //设置订单号
        chargingProcessVO.setOrderNo(chargingData.getOrderNo());
        //设置总花费
        chargingProcessVO.setTotalCost(chargingData.getTotalCost());
        //设置总充电度数
        chargingProcessVO.setTotalCapacity(chargingData.getTotalChargingCapacity());
        //设置总充电时间
        //获取当前时间
        Long currentTime = System.currentTimeMillis();
        //获取充电开始时间 当前时间 - 第一次同步的时间 = 已经充电的时间 总充电时间
        Long totalChargingTime = currentTime - chargingData.getChargingStartTime();
        //chargingProcessVO.setTotalTime(totalChargingTime);



        // 将时间戳转换为LocalDateTime对象
        LocalDateTime startDateTime =
                LocalDateTime.
                        ofEpochSecond(chargingData.getChargingStartTime() / 1000, 0, java.time.ZoneOffset.UTC);
        LocalDateTime endDateTime =
                LocalDateTime.
                        ofEpochSecond(currentTime / 1000, 0, java.time.ZoneOffset.UTC);
        // 使用 Duration 计算两个时间点之间的时间间隔
        Duration duration = Duration.between(startDateTime, endDateTime);
        long seconds = duration.getSeconds();
        long hour = seconds / 3600;//每小时3600秒
        long minute = seconds % 3600 / 60; //每分钟60秒
        long second = seconds % 60; //剩余秒

        //设置小时
        chargingProcessVO.setHours(hour);
        //设置分钟
        chargingProcessVO.setMinutes(minute);
        //设置秒
        chargingProcessVO.setSeconds(second);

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


    /**
     * 通过 充电站id 查询计价规则列表
     *
     *   * 数据库 和 Redis配合的逻辑 CacheAside 旁路缓存
     *   * 1 获取Redis缓存
     *   * 2 如果Redis缓存有数据，则返回Redis缓存数据
     *   * 3 如果Redis缓存没有数据，则从数据库中获取数据
     *   * 4 如果数据库有数据，保存数据到Redis 缓存中，返回数据库中的数据
     *   * 5 如果数据库没有数据 则返回null
     * @param stationId
     * @return
     */
    private List<CostRulePO> getCostRuleByStationId(Integer stationId) {
        //1 通过场站id 从Redis查询 计价规则列表
        List<CostRulePO> redisCostRulePOList = costRuleCacheRepository.getCostRuleListByStationId(stationId);
        //2 判断 Redis 是否有数据
        if (redisCostRulePOList != null) {
            //2.1 Redis 有数据 返回
            return redisCostRulePOList;
        }else {
            //2.2 Redis 没有数据
            //2.3 通过 场站id 从数据库查询 计价规则列表
            List<CostRulePO> costRulePOList = costRuleRepository.getCostRuleListByStationId(stationId);
            //2.4  判断 数据库 是否有数据
            if (costRulePOList != null) {
                //2.5 数据库 有数据
                //2.6 保存数据库中的数据到 Redis 中
                costRuleCacheRepository.saveCostRule(stationId,costRulePOList);
                return costRulePOList;
            }
        }
        return null;
    }


    /**
     * 操作数据库的仓储层
     */
    @Autowired
    private CostRuleRepository costRuleRepository;

    /**
     * 操作缓存Redis的仓储层
     */
    @Autowired
    private CostRuleCacheRepository costRuleCacheRepository;

    /**
     * 通过当前时间和充电站id匹配一个计价规则
     * 1 从数据库查询 场站id 对应的所有计价规则 然后通过 代码 匹配
     *      where station_id = ?
     * 2 从数据库 直接查询 匹配的计价规则 不推荐  数据库查询 比较慢
     *      where station_id = ? and start_time <= ? and end_time > ? and gun_type = ?
     * 3 推荐 从缓存 场站id 对应的所有计价规则 然后通过 代码 匹配 够用 一个站 不会有太多条 计价规则
     *      get COST_RULE_5   key  COST_RULE_站id
     * 4 从缓存 直接查询 匹配的计价规则  不好实现  Redis 简单粗暴 不要条件的查询 要精确定位 条件就加到key上
     *     get COST_RULE_    key COST_RULE_站id_枪类型_时间 ？
     *     COST_RULE_站id_枪类型  COST_RULE_站id_快 COST_RULE_站id_慢  放的具体的数据 然后通过代码匹配
     *
     * @param stationId
     * @param currentHour
     * @param gunType
     * @return
     */
    private CostRulePO getMatchCostRule(Integer stationId, Integer currentHour, Integer gunType) {
        List<CostRulePO> costRulePOList = getCostRuleByStationId(stationId);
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
