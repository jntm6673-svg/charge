package cn.tedu.charging.device.service.impl;

import cn.tedu.charging.device.dao.mapper.StationMapper;
import cn.tedu.charging.device.pojo.po.StationPO;
import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 设备业务实现类
 */
@Slf4j
@Service
public class DeviceServiceImpl implements DeviceService {


    /**
     * 查询附近充电站
     * @return
     */
    @Override
    public List<StationVO> nearStation(Double longitude, Double latitude, Double distance) {
        return Collections.emptyList();
    }

    /**
     * //1 从数据库查询场站信息
     * //2 保存场站信息到Redis的GEO中
     */
    @Override
    public void initStationData() {
        //从数据库查询场站信息
        List<StationPO> allStations = getAllStations();
        //保存场站信息到Redis的GEO中
        saveStation2RedisGeo(allStations);
    }


    /**
     * 保存场站信息到Redis的GEO中
     * redisTemplate.opsForGeo() 操作GEO类型
     * @return
     */
    private void saveStation2RedisGeo(List<StationPO> allStations) {
        //redisTemplate.opsForGeo() 操作GEO类型
        GeoOperations geoOperations = redisTemplate.opsForGeo();
        //for (StationPO allStation : allStations) {}
        //循环遍历所有场站信息
        allStations.forEach(stationPO -> {
            Double stationLng = stationPO.getStationLng();
            Double stationLat = stationPO.getStationLat();
            //创建Point对象 点 充电站的经纬度
            Point point = new Point(stationLng, stationLat);
            //保存到Redis的GEO中
            //Long add(K key, Point point, M member); //GEOADD 命令
            //key  stations
            //point  充电站的经纬度 点
            //member 充电站的信息
            geoOperations.add("stations", point, stationPO);
        });

    }


    /**
     * 获取所有场站信息
     * @return
     */
    private List<StationPO> getAllStations(){
        return stationMapper.selectList(null);
    }


    @Autowired
    private StationMapper stationMapper;

    @Override
    public StationVO detail(Integer stationId) {
        //通过id 查询 场站信息
        StationPO stationPO = getStationPOById(stationId);
        //2 判断 stationPO 是否为空
        if (stationPO != null) {
            StationVO stationVO = new StationVO();
            //赋值 返回结果
            stationVO.setId(stationPO.getId());
            //如果字段很多，需要写很多行的代码
            //Spring提供的工具类 BeanUtils.copyProperties(源对象，目标对象)
            BeanUtils.copyProperties(stationPO,stationVO);
            return stationVO;
        }
        return null;
    }




    /**
     * 获取充电站详情
     * 数据库 和 Redis配合的逻辑 CacheAside 旁路缓存
     * 1 获取Redis缓存
     * 2 如果Redis缓存有数据，则返回Redis缓存数据
     * 3 如果Redis缓存没有数据，则从数据库中获取数据
     * 4 如果数据库有数据，保存数据到Redis 缓存中，返回数据库中的数据
     * 5 如果数据库没有数据 则返回null
     * @param stationId
     * @return
     */
    private StationPO getStationPOById(Integer stationId) {
        //1 通过场站id 从Redis查询场站信息
        StationPO redisStationPO = getStationByRedis(stationId);
        //2 判断 Redis 是否有数据
        if (redisStationPO != null) {
            //2.1 Redis 有数据 返回
            return redisStationPO;
        }else {
            //2.2 Redis 没有数据
            //2.3 通过场站id 从数据库查询场站信息
            StationPO stationDBPO = getStationByDB(stationId);
            //2.4  判断 数据库 是否有数据
            if (stationDBPO != null) {
                //2.5 数据库 有数据
                //2.6 保存数据库中的数据到 Redis 中
                saveStationPO2Redis(stationDBPO);
                return stationDBPO;
            }
        }
        return null;
    }


    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 从redis查询充电站的详情
     * @param stationId
     * @return
     *
     *  //redisTemplate 提供了很多 ops 开始的方法
     *         // opsForValue 操作字符串类型的数据
     *         // opsForList 操作列表类型数据
     *         // opsForSet 操作集合类型数据
     *         // opsForHash 操作哈希类型数据
     *         // opsForZSet 操作有序集合类型数据
     */
    private StationPO getStationByRedis(Integer stationId) {
        //redisTemplate.opsForValue(); 操作字符串类型的数据
        //泛型 key String value StationPO
        ValueOperations<String, StationPO> valueOperations = redisTemplate.opsForValue();
        //定义场站信息 redis 的key  station_detail_1
        String key = "station_detail_" + stationId;
        //valueOperations.get 获取指定key的value
        StationPO stationPO  = valueOperations.get(key);
        return stationPO;
    }

    /**
     * 保存场站信息到Redis
     * @param stationPO
     */
    private void saveStationPO2Redis(StationPO stationPO) {
        //redisTemplate.opsForValue(); 操作字符串类型的数据
        //泛型 key String value StationPO
        ValueOperations<String, StationPO> valueOperations = redisTemplate.opsForValue();
        //定义场站信息 redis 的key  station_detail_1
        String key = "station_detail_" + stationPO.getId();
        //valueOperations.set 保存 key 和 value到redis
        valueOperations.set(key, stationPO);
    }

    /**
     * 从数据库查询充电站的详情
     * @param stationId
     * @return
     */
    private StationPO getStationByDB(Integer stationId) {
        StationPO stationPO = stationMapper.selectById(stationId);
        return stationPO;
    }
}
