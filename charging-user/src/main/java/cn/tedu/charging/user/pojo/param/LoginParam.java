package cn.tedu.charging.user.pojo.param;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class LoginParam {

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    String username;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    String password;
}
