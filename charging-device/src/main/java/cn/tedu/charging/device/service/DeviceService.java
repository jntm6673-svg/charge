package cn.tedu.charging.device.service;

import cn.tedu.charging.common.pojo.param.UpdateGunStatusParam;
import cn.tedu.charging.device.pojo.vo.StationVO;

import java.util.List;

public interface DeviceService {

    StationVO detail(Integer stationId);

    List<StationVO> nearStation(Double longitude, Double latitude, Double distance);

    void initStationData();

    Boolean updateGunStatus(UpdateGunStatusParam updateGunStatusParam);
}
