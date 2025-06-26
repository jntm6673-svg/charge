package cn.tedu.charging.device.service;

import cn.tedu.charging.device.pojo.vo.StationVO;

import java.util.List;

public interface DeviceService {
    List<StationVO> nearStation();

    StationVO detail(Integer stationId);
}
