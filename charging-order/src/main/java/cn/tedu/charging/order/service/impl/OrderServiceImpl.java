package cn.tedu.charging.order.service.impl;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.pojo.param.UpdateGunStatusParam;
import cn.tedu.charging.common.pojo.vo.UserDetailVO;
import cn.tedu.charging.common.utils.JsonUtils;
import cn.tedu.charging.order.common.GunStatus;
import cn.tedu.charging.order.common.MqttConstants;
import cn.tedu.charging.order.feign.DeviceFeignClient;
import cn.tedu.charging.order.feign.UserFeignClient;
import cn.tedu.charging.order.mqtt.MqttProducer;
import cn.tedu.charging.order.pojo.dto.ChargingCommandDto;
import cn.tedu.charging.order.pojo.param.OrderAddParam;
import cn.tedu.charging.order.rabbit.RabbitMQProducer;
import cn.tedu.charging.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.UUID;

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

        log.debug("生成唯一的订单号");
        String orderNo = generateOrderNo();
        log.debug("生成唯一的订单号:{}",orderNo);

        Integer userId = orderAddParam.getUserId();
        log.debug("调用用户服务获取用户信息车辆信息,入参:{}",userId);
        //UserDetailVO userDetailVO = getUserDetailByUserId(userId);
        UserDetailVO userDetailVO = getUserDetailByUserIdByFeignClient(userId);
        log.debug("调用用户服务获取用户信息车辆信息,入参:{},出参:{}",userId,userDetailVO);
        if (userDetailVO == null) {
            log.error("创建订单,用户不存在,入参:{}",userId);
            //抛出异常 异常处理
        }

        Integer gunId = orderAddParam.getGunId();
        log.debug("调用设备服务修改枪的状态改为已使用,入参:{}",gunId);
        Boolean result = updateGunStatus(gunId);
        log.debug("调用设备服务修改枪的状态改为已使用,入参:{},出参:{}",gunId,result);
        Integer pileId = orderAddParam.getPileId();
        log.debug("给设备发送开始充电指令,入参-订单号:{},桩id:{},枪id:{}",orderNo,pileId,gunId);
        Boolean startChargingResult = startCharging(orderNo, pileId, gunId);
        log.debug("给设备发送开始充电指令,入参-订单号:{},桩id:{},枪id:{},出参:{}",orderNo,pileId,gunId,startChargingResult);

        log.debug("发送消息到RabbitMQ，订单号:{}",orderNo);
        Boolean rabbitMqSendResult = sendMessage(orderNo);
        log.debug("发送消息到RabbitMQ，订单号:{},出参:{}",orderNo,rabbitMqSendResult);

        return orderNo;
    }


    @Autowired
    private RabbitMQProducer rabbitMQProducer;

    /**
     * 发送消息
     */
    private Boolean sendMessage(String orderNo){
        return rabbitMQProducer.send(orderNo);
    }

    @Autowired
    private MqttProducer mqttProducer;


    /**
     * 给设备发送开始充电指令
     * @param orderNo
     */
    private Boolean startCharging(String orderNo, Integer pileId, Integer gunId) {
        //1>定义topic
        //区分消息要发送到不同的设备 不同的充电桩 用不同的topic区分  /topic/charging/start/桩id
        String topic = MqttConstants.TOPIC_CHARGING_START + pileId;
        //2>定义消息
        //明确业务目标 订单服务 告诉 设备 要做的事情
        //订单服务告诉 充电桩 pileId  用哪个枪 gunId  给哪个订单 orderNo  干什么事情 START_CHARGING_COMMAND 开始充电
        ChargingCommandDto chargingCommandDto = new ChargingCommandDto();
        chargingCommandDto.setOrderNo(orderNo);
        chargingCommandDto.setPileId(pileId);
        //订单服务给设备发送消息的时候 需要携带着枪id，表示具体用哪个枪开始充电
        chargingCommandDto.setGunId(gunId);
        //开始充电指令
        chargingCommandDto.setCommand(MqttConstants.START_CHARGING_COMMAND);
        //3>转换消息
        //把chargingCommandDto转换成json字符串
        String json = JsonUtils.toJson(chargingCommandDto);
        //4>发送消息
        mqttProducer.sendMessage(topic,json);
        return true;
    }


    @Autowired
    private DeviceFeignClient deviceFeignClient;
    /**
     * 更新枪的状态
     * @param gunId
     * @return
     */
    private Boolean updateGunStatus(Integer gunId) {
        UpdateGunStatusParam updateGunStatusParam = new UpdateGunStatusParam();
        updateGunStatusParam.setGunId(gunId);
        updateGunStatusParam.setGunStatus(GunStatus.CHARGING); //1 不推荐直接写死 魔数 应该改为常量
        JsonResult<Boolean> booleanJsonResult = deviceFeignClient.updateGunStatus(updateGunStatusParam);
        if (booleanJsonResult != null) {
            return booleanJsonResult.getData();
        }
        return false;
    }

    /**
     * 生成唯一的订单号
     * 生成订单号
     *      * 唯一性
     *      *  1 UUID 随机并且唯一 Random  UUId 不推荐
     *      *  2 自增的数据库主键  递增 不重复 唯一  分库分表下不能保证唯一 会重复 表的自增是表的维度 分表 订单表分为100张表 每个表都自增 有可能重复
     *
     *      * 全局唯一性：不能出现重复的ID号，既然是唯一标识，这是最基本的要求。
     *      * 趋势递增：在MySQL InnoDB引擎中使用的是聚集索引，由于多数RDBMS使用B-tree的数据结构来存储索引数据，在主键的选择上面我们应该尽量使用有序的主键保证写入性能。
     *      * 单调递增：保证下一个ID一定大于上一个ID，例如事务版本号、IM增量消息、排序等特殊需求。
     *      * 信息安全：如果ID是连续的，恶意用户的扒取工作就非常容易做了，直接按照顺序下载指定URL即可；如果是订单号就更危险了，竞对可以直接知道我们一天的单量。所以在一些应用场景下，会需要ID无规则、不规则。
     *      *
     *      * 分布式id生成器 分布式场景下 生成唯一的id
     *      * 雪花算法  https://www.jianshu.com/p/1af94260664a  twitter的snowflake算法  (分布式id生成器)
     *      * 美团leaf https://tech.meituan.com/2017/04/21/mt-leaf.html
     *
     *      MVP 业务刚刚开始 先自己生成
     *      100000 + 随机数  + 时间戳
     *
     */
    private String generateOrderNo(){
        //1 前缀
        String prefix = "100000";
        Random random = new Random();
        //2 随机数  10000
        int number = random.nextInt(10000);
        //3 时间戳
        long now = System.currentTimeMillis();
        return prefix + "_" + number + "_" + now;
    }


    @Autowired
    private UserFeignClient userFeignClient;


    /**
     * 调用用户服务获取用户信息
     * userFeignClient
     */
    private UserDetailVO getUserDetailByUserIdByFeignClient(Integer userId) {
        JsonResult<UserDetailVO> detail = userFeignClient.detail(userId);
        if (detail != null) {
            return detail.getData();
        }
        return null;
    }


    @Autowired
    private RestTemplate restTemplate;

    /**
     * 调用用户服务获取用户信息
     * restTemplate.exchange
     */
    private UserDetailVO getUserDetailByUserIdByRestTemplate(Integer userId) {
        // 直接拼接方式
        // String url = "http://localhost:8080/user/detail/" + userId; //入参拼接到接口地址
        //占位符 地址写死 不对 应该修改为服务名称 URL从硬编码的localhost:8080
        //String url = "http://localhost:8080/user/detail/{userId}";
        //使用服务名称代替IP地址（charging-user 需在Nacos注册）
        String url = "http://charging-user/user/detail/{userId}";
        //返回类型 JsonResult<UserDetailVO>
        ParameterizedTypeReference<JsonResult<UserDetailVO>> reptypeReference = new ParameterizedTypeReference<JsonResult<UserDetailVO>>() {};
        //2 调用方式 exchange （交换）调用接口 1 接口地址 url,2 调用方式 GET 3 入参 4  返回类型 reptypeReference  5 占位符  入参 userId
        ResponseEntity<JsonResult<UserDetailVO>> exchange = restTemplate.exchange(url, HttpMethod.GET, null, reptypeReference, userId);
        JsonResult<UserDetailVO> body = exchange.getBody();
        UserDetailVO data = body.getData();
        //JsonResult 统一返回结果的 响应数据
        return data;
    }
}
