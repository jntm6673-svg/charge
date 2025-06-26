package cn.tedu.charging.device.pojo.vo;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 充电站的VO类
 * 给页面展示的 数据
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class StationVO {

    Integer id;
    /**
     * 充电站编号
     */
    String stationCode;
    /**
     * 充电站名称
     *
     */
    String stationName;

    /**
     * 纬度
     */
    Double stationLat;
    /**
     * 经度
     */
    Double stationLng;

}
