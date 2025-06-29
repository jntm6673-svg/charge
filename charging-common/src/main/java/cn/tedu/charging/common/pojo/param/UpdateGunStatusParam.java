package cn.tedu.charging.common.pojo.param;


import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UpdateGunStatusParam {

    /**
     * 枪id
     */
    Integer gunId;

    /**
     * 枪状态
     * 1:空闲 2:使用中
     * 3:故障中 4:离线
     */
    Integer gunStatus;
}
