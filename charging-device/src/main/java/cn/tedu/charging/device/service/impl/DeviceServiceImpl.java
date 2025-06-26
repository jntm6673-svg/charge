package cn.tedu.charging.device.service.impl;

import cn.tedu.charging.device.dao.mapper.StationMapper;
import cn.tedu.charging.device.pojo.po.StationPO;
import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
    public List<StationVO> nearStation() {
        List<StationVO> stationVOList = new ArrayList<>();
        StationVO stationVO = new StationVO();
        stationVO.setId(1);
        stationVO.setStationName("充电站1");
        stationVOList.add(stationVO);
        return stationVOList;
    }

    @Autowired
    private StationMapper stationMapper;

    @Override
    public StationVO detail(Integer stationId) {
        //1 通过场站id 从Redis查询场站信息
        StationPO redisStationPO = getStationByRedis(stationId);
        //2 判断 Redis 是否有数据
        if (redisStationPO != null) {
            //2.1 Redis 有数据
            StationVO stationVO = new StationVO();
            //赋值 返回结果
            stationVO.setId(redisStationPO.getId());
            //如果字段很多，需要写很多行的代码
            //Spring提供的工具类 BeanUtils.copyProperties(源对象，目标对象)
            BeanUtils.copyProperties(redisStationPO,stationVO);
            return stationVO;
        }else {
            //2.2 Redis 没有数据
            //2.3 通过场站id 从数据库查询场站信息
            StationPO stationDBPO = getStationByDB(stationId);
            //2.4  判断 数据库 是否有数据
            if (stationDBPO != null) {
                //2.5 数据库 有数据
                //2.6 保存数据库中的数据到 Redis 中
                saveStationPO2Redis(stationDBPO);
                StationVO stationVO = new StationVO();
                //赋值 返回结果
                // NPE 空指针异常 访问了空对象 的属性或方法
                // redisStationPO null --> null.getId()
                stationVO.setId(stationDBPO.getId());
                //如果字段很多，需要写很多行的代码
                //Spring提供的工具类 BeanUtils.copyProperties(源对象，目标对象)
                BeanUtils.copyProperties(stationDBPO,stationVO);
                return stationVO;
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
