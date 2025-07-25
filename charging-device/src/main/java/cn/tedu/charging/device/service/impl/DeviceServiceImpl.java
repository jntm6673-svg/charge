package cn.tedu.charging.device.service.impl;

import cn.tedu.charging.common.pojo.param.UpdateGunStatusParam;
import cn.tedu.charging.device.dao.mapper.StationMapper;
import cn.tedu.charging.device.pojo.po.StationPO;
import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import com.alibaba.nacos.shaded.org.checkerframework.checker.units.qual.K;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备业务实现类
 */
@Slf4j
@Service
public class DeviceServiceImpl implements DeviceService {


    /**
     * 查询附近充电站
     *
     * redisTemplate.opsForGeo() 操作GEO类型 用来存储位置和位置的计算
     * Redis 常用的 5个数据类型 ： String、List、Set、ZSet、Hash
     * redisTemplate.opsForHash() 操作HASH类型  存储场站信息 共享 所有的站一个Hash 独享一个站一个hash
     * redisTemplate.opsForValue() 操作字符串类型  存储场站信息 独享 一个站一个值
     * redisTemplate.opsForZSet() 操作ZSET类型 不重复 能排序 各种的排行榜 销量排行榜 粉丝排行榜 热点排行榜
     * redisTemplate.opsForSet() 操作SET类型 不重复  [1,2,3,4]
     * redisTemplate.opsForList() 操作LIST类型  [0,3,2,4]
     *      简单的消息队列
     *          一边放 另一边取
     *          左放数据 --> [0] --> 右取数据
     *          左取数据 <-- [0] <-- 右放数据
     *      简单的栈
     *          一边放 同一边取
     *             左放数据 -->[0]
     *             左取数据 <--[0]
     *             [0] <--右放数据
     *             [0] -->右取数据
     *
     *
     * @return
     */
    @Override
    public List<StationVO> nearStation(Double longitude, Double latitude, Double distance) {
        //redisTemplate.opsForGeo() 操作GEO类型
        GeoOperations geoOperations = redisTemplate.opsForGeo();
        //泛型 key String value StationPO
        ValueOperations<String, StationPO> valueOperations = redisTemplate.opsForValue();







        //Redis Hash 类型 Map<String,Map<K,V>> Redis的类型描述的是 value 是Map
        HashOperations hashOperations = redisTemplate.opsForHash();

        //Redis Hash 类型 Map<String,Map<K,V>> Redis的类型描述的是 value 是Map
        HashOperations<String,String,StationPO> shareHashOperations = redisTemplate.opsForHash();


        //通过用户的入参 经纬度 创建一个点
        Point point = new Point(longitude,latitude);
        //通过入参 距离 创建 Distance 单位 千米
        Distance radius = new Distance(distance, Metrics.KILOMETERS);
        //通过 用户的位置 和 要查找的范围 创建一个圆形
        Circle circle = new Circle(point,radius);
        //geoOperations.radius 查询圆形范围内的所有点
        GeoResults<RedisGeoCommands.GeoLocation<Integer>>
                stations = geoOperations.radius(STATION_GEO_KEY, circle);
        List<GeoResult<RedisGeoCommands.GeoLocation<Integer>>>
                content = stations.getContent();
        //定义返回结果 List<StationVO>
        List<StationVO> list = new ArrayList<>();
        for (GeoResult<RedisGeoCommands.GeoLocation<Integer>> geoLocationGeoResult : content) {
            //name 表示的是 存的时候的 那个 member 存一起 场站信息 分开存 是 场站id
            Integer stationId = geoLocationGeoResult.getContent().getName();
            String key = STATION_DETAIL_KEY + stationId;
            //GET 一个个取 multiGet 批量获取 List<V> multiGet(Collection<K> keys);
            StationPO stationPO = valueOperations.get(key);


            String bigKey = STATION_DETAIL_HASH_KEY + stationPO.getId();
            //Map<Key,Map<K,V>> entries 通过 Key 获取 Map<K,V>
            Map entries = hashOperations.entries(bigKey);
            //Map<Key,Map<K,V>>  get  通过 Key 和 K 取 V
            Object stationNameByGet = hashOperations.get(bigKey, "stationName");
            //Map<Key,Map<K,V>> put  通过 Key 和 K 更新 V  局部更新
            //hashOperations.put(bigKey, "stationName", stationPO.getStationName());
            //Map<Key,Map<K,V>> put  通过 Key 和 K 增加 V  局部更新
            //hashOperations.increment(bigKey, "gunCount", 1);
            //field

            //HSET key field value [field value ...]
            // CommandType.HSET
            hashOperations.put(bigKey, "stationName", stationPO.getStationName());

            log.debug("stationNameByGet:{}",stationNameByGet);
            Object stationName = entries.get("stationName");
            Object stationCode = entries.get("stationCode");
            Object stationLng = entries.get("stationLng");
            Object stationLat = entries.get("stationLat");
            Object id = entries.get("id");


            //创建一个vo对象
            StationVO stationVO = new StationVO();
            //分别赋值给vo对象
            stationVO.setId(Integer.parseInt(String.valueOf(id)));
            stationVO.setStationName(String.valueOf(stationName));
            stationVO.setStationCode(String.valueOf(stationCode));
            stationVO.setStationLng(Double.valueOf(String.valueOf(stationLng)));
            stationVO.setStationLat(Double.valueOf(String.valueOf(stationLat)));


            //共享hash
            StationPO shareStationPO = shareHashOperations.get(STATION_DETAIL_HASH_SHARE_KEY, String.valueOf(stationId));
            log.debug("从共享的Hash获取场站基本信息 id:{},基本信息:{}",id,shareStationPO);
            //创建一个vo对象
            //StationVO stationVO = new StationVO();
            //拷贝属性 stationPO 到 stationVO
            //BeanUtils.copyProperties(stationPO,stationVO);
            //stationVO 添加到list中
            list.add(stationVO);
        }
        //返回结果
        return list;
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
     * 更新枪状态
     * @param updateGunStatusParam
     * @return
     */
    @Override
    public Boolean updateGunStatus(UpdateGunStatusParam updateGunStatusParam) {
        //更新 charging_gun_info todo
        return true;
    }

    //存储场站位置信息的Redis key
    private String STATION_GEO_KEY = "stations_geo_key";
    //存储场站详情信息的Redis key
    private String STATION_DETAIL_KEY = "stations_detail_";

    //存储场站详情信息的Redis key
    private String STATION_DETAIL_HASH_KEY = "stations_detail_hash_";


    //存储场站详情信息的Redis key
    private String STATION_DETAIL_HASH_SHARE_KEY = "stations_detail_hash_share";

    /**
     * 保存场站信息到Redis的GEO中
     * redisTemplate.opsForGeo() 操作GEO类型
     * @return
     */
    private void saveStation2RedisGeo(List<StationPO> allStations) {
        //redisTemplate.opsForGeo() 操作GEO类型
        GeoOperations geoOperations = redisTemplate.opsForGeo();
        //泛型 key String value StationPO
        //Redis String 类型 Map<String,value> Redis的类型描述的是 value 是String
        ValueOperations<String, StationPO> valueOperations = redisTemplate.opsForValue();
        //Redis Hash 类型 Map<String,Map<K,V>> Redis的类型描述的是 value 是Map
        HashOperations hashOperations = redisTemplate.opsForHash();
        //for (StationPO allStation : allStations) {}
        //循环遍历所有场站信息
        //定义的是 Map<K,V> Key id value  StationPO
        Map<String,StationPO> shareMap = new HashMap<>();

        allStations.forEach(stationPO -> {
            Double stationLng = stationPO.getStationLng();
            Double stationLat = stationPO.getStationLat();
            //创建Point对象 点 充电站的经纬度
            Point point = new Point(stationLng, stationLat);
            //保存到Redis的GEO中
            //Long add(K key, Point point, M member); //GEOADD 命令
            //key  stations
            //point  充电站的经纬度 点
            //member 充电站的信息 把场站的位置信息和基本信息存到了一起
            //geoOperations.add("stations", point, stationPO);
            //member 充电站的id 把场站的位置信息和基本信息分开存 GEO存位置 String 存储基本信息
            //基本信息 可以复用 给 充电站详情使用
            //geoOperations.add 也支持批量存
            geoOperations.add(STATION_GEO_KEY, point, stationPO.getId());
            //定义场站信息 redis 的key  station_detail_1
            String key = STATION_DETAIL_KEY + stationPO.getId();
            //valueOperations.set 保存 key 和 value到redis
            //multiSet 批量保存 multiSet void multiSet(Map<? extends K, ? extends V> map);
            valueOperations.set(key, stationPO);

            //通过Hash存 独享 一个站一个Hash
            //Map<Key,Map<K,V>>  Key 大key   K 小key field HashKey V 具体的值
            //定义的是  Key
            String bigKey = STATION_DETAIL_HASH_KEY + stationPO.getId();
            //定义的是 Map<K,V>
            Map<String,Object> map = new HashMap<>();
            //一个 stationPO 按照 属性 拆开了
            map.put("id",stationPO.getId());
            map.put("stationName",stationPO.getStationName());
            map.put("stationCode",stationPO.getStationCode());
            map.put("stationLat",stationPO.getStationLat());
            map.put("stationLng",stationPO.getStationLng());
            //hashOperations.putAll 批量保存
            //Map<K,V> 放到  Map<Key,Map<K,V>>
            hashOperations.putAll(bigKey, map);





            //每个站
            shareMap.put(String.valueOf(stationPO.getId()),stationPO);

        });
        //通过Hash存 共享 所有站一个Hash
        //Map<Key,Map<K,V>>  Key 大key   K 小key HashKey V 具体的值
        //定义的是 Key
        String shareBigKey = STATION_DETAIL_HASH_SHARE_KEY;
        //hashOperations.putAll 批量保存
        //Map<K,V> 放到  Map<Key,Map<K,V>>
        hashOperations.putAll(shareBigKey, shareMap);
    }


    /**
     * 获取所有场站信息
     * @return
     */
    private List<StationPO> getAllStations(){
        //现在的场站的数据不多，可以全部查询，如果数据量比较大，可以分页查询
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
        String key = STATION_DETAIL_KEY + stationPO.getId();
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
