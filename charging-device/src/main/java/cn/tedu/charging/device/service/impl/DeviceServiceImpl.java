package cn.tedu.charging.device.service.impl;

import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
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
    public List<StationVO> nearStation() {
        List<StationVO> stationVOList = new ArrayList<>();
        StationVO stationVO = new StationVO();
        stationVO.setId(1);
        stationVO.setName("充电站1");
        stationVOList.add(stationVO);
        return stationVOList;
    }
}
