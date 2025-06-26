package cn.tedu.charging.device.pojo.po;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("charging_station")
public class StationPO {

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
