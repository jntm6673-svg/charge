package cn.tedu.charging.order.pojo.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 创建订单的参数
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class OrderAddParam {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    Integer userId;

    /**
     * 充电桩id
     */
    @ApiModelProperty(value = "充电桩id")
    Integer pileId;

    /**
     * 充电枪id
     */
    @ApiModelProperty(value = "充电枪id")
    Integer gunId;
}
