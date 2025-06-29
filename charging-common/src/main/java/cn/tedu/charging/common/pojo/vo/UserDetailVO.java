package cn.tedu.charging.common.pojo.vo;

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
    Integer id;

    /**
     * 昵称
     */
    String nickName;

    /**
     * 车辆id
     * 用户注册app后 在充电之前需要绑定车辆
     * 绑定后我们在数据库表插入绑定信息 生成车辆id
     * 目前 只支持用户绑定一个车辆 返回一个id
     * 如果后续 想实现一个用户绑定多个车辆 设备会读取到车的信息
     * 车 插上充电枪后 会读取车的信息 到底是给哪个车充电的
     */
    Integer carId;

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
