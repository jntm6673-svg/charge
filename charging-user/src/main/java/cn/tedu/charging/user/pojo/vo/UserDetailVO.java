package cn.tedu.charging.user.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * 用户详情
 * VO view object
 * 视图对象
 * 页面展示 或者 给接口调用方 返回的数据对象
 *
 * @Data 注解 会自动生成  get set toString equals hashCode
 * @FieldDefaults 注解 会自动生成 字段的 访问修饰符
 */
@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UserDetailVO {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    Integer id;

    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称")
    String nickName;

  /*  *//**
     * 获取用户id 读方法
     * @return
     *//*
    public Integer getId() {
        return id;
    }

    *//**
     * 设置用户id 写方法
     * @param id
     *//*
    public void setId(Integer id) {
        this.id = id;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }*/
}
