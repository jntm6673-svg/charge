package cn.tedu.charging.device.service.impl;

import cn.tedu.charging.device.dao.mapper.StationMapper;
import cn.tedu.charging.device.pojo.po.StationPO;
import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
        //通过场站id 查询场站信息
        StationPO stationPO = getStationByDB(stationId);
        if (stationPO != null) {
            StationVO stationVO = new StationVO();
            //赋值
            stationVO.setId(stationPO.getId());
            //如果字段很多，需要写很多行的代码
            //Spring提供的工具类 BeanUtils.copyProperties(源对象，目标对象)
            BeanUtils.copyProperties(stationPO,stationVO);
            return stationVO;
        }
        return null;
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
