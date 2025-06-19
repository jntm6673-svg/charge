package cn.tedu.charging.order.service.impl;

import cn.tedu.charging.order.pojo.param.OrderAddParam;
import cn.tedu.charging.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 订单业务实现类
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    /**
     * 订单服务要想使用用户服务
     * 必须要通过接口来进行通信
     * 调用用户服务的用户详情接口
     * 不能通过 订单服务 依赖用户 使用用户服务的UserService 来获取用户详情信息
     *
     *
     * 我们可以通过 小刀 或者 浏览器 调用 用户服务接口，获取用户详情信息
     *
     * 我们要在订单服务 通过 java代码 调用 用户服务 的 详情接口 获取 用户详情
     */
    //@Autowired
    //private UserService userService;



    /**
     * 创建订单
     * @param orderAddParam
     * @return
     */
    @Override
    public String createOrder(OrderAddParam orderAddParam) {
        //订单服务 调用用户服务 获取用户信息



        return "666";
    }
}
