package cn.tedu.charging.user.pojo;

import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class WxLoginData {

    String session_key;

    /**
     * 微信登录返回的openId
     * 微信用户在 微信平台的 唯一标识
     */
    String openid;
}
