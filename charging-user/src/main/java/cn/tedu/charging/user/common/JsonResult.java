package cn.tedu.charging.user.common;

import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 统一接口响应结果
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class JsonResult {

    /**
     * 状态码
     */
    Integer code;

    /**
     * 提示消息
     */
    String message;

    /**
     * 响应数据
     */
    Object data;

    /**
     * 响应成功
     * @param data 响应数据
     * @return 响应结果
     */
    public static JsonResult ok(Object data) {
        JsonResult jsonResult = new JsonResult();
        jsonResult.code = 200; //200 表示成功 当然也可以自定义业务码 用 5000 表示成功
        jsonResult.message = "操作成功";
        jsonResult.data = data;
        return jsonResult;
    }
}
