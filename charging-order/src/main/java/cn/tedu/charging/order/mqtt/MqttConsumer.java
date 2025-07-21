package cn.tedu.charging.order.mqtt;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.common.utils.JsonUtils;
import cn.tedu.charging.order.common.MqttConstants;
import cn.tedu.charging.order.dao.mapper.ChargingFailMapper;
import cn.tedu.charging.order.dao.mapper.ChargingSuccessMapper;
import cn.tedu.charging.order.feign.DeviceFeignClient;
import cn.tedu.charging.order.pojo.dto.ChargingProcessDto;
import cn.tedu.charging.order.pojo.dto.ChargingResultDto;
import cn.tedu.charging.order.pojo.dto.MessageDto;
import cn.tedu.charging.order.pojo.po.ChargingFailPO;
import cn.tedu.charging.order.pojo.po.ChargingProcessPO;
import cn.tedu.charging.order.pojo.po.ChargingSuccessPO;
import cn.tedu.charging.order.quartz.DeviceCheckJob;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * eqmx 的消费者
 * 用来 消费 设备给emqx发送的消息
 * @Author: goodman
 * @Date: 2025/2/24 21:25
 */
@Slf4j
public class MqttConsumer implements MqttCallbackExtended {


    //@Autowired
    //private ChargingFailMapper chargingFailMapper;

    //@Autowired
    //private ChargingSuccessMapper chargingSuccessMapper;

    private MqttClient mqttClient;

    private MqttContext mqttContext;

    /**
     * 可以通过 构造方法 把容器中的 MqttClient 传递进来
     * MqttConsumer的变量 mqttClient 来接受
     * @param mqttClient
     */
    public MqttConsumer(MqttClient mqttClient,MqttContext mqttContext) {
        this.mqttClient = mqttClient;
        this.mqttContext = mqttContext;
    }



    /**
     * 连接成功的时候
     * 订单服务 和 EMQX 连接成功后，会调用 connectComplete
     * @param reconnect If true, the connection was the result of automatic reconnect.
     * @param serverURI The server URI that the connection was made to.
     */
    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        log.debug("connectComplete被调用了  表示订单服务和EMQX连接完成");
        //订单服务在和EMQX连接成功后，通过MqttClient 订阅
        //设备给订单发送<开始充电结果>的topic 返回 设备是否能充电 开始成功 或者 开始失败
        String chargingResultTopic = MqttConstants.TOPIC_CHARGING_RESULT;
        //设备给订单发送<充电进度>的topic 返回的是 设备充电的进度 1度 5度 10度 直到充电完成
        String chargingProgressTopic = MqttConstants.TOPIC_CHARGING_PROGRESS;

        try {
            log.debug("订单服务订阅 <开始充电结果>的topic:{}",chargingResultTopic);
            mqttClient.subscribe(chargingResultTopic);
            log.debug("订单服务成功订阅<开始充电结果>的topic:{}",chargingResultTopic);

            log.debug("订单服务订阅 <充电进度> 的topic:{}",chargingProgressTopic);
            mqttClient.subscribe(chargingProgressTopic);
            log.debug("订单服务成功订阅 <充电进度> topic:{}",chargingProgressTopic);

        } catch (MqttException e) {
            log.error("订阅topic:{} 失败",chargingResultTopic,e);
        }
    }

    /**
     *  连接成功后，如果连接断开，会调用 connectionLost
     * @param cause the reason behind the loss of connection.
     */
    @Override
    public void connectionLost(Throwable cause) {
        log.error("connectionLost 被调用了，连接断开:",cause);
    }

    /**
     * 设备发送消息到一个topic  /topic/charging/result
     * 如果订单服务订阅了这个topic connectComplete 连接成功后订阅 /topic/charging/result
     * 消息就会到达这个topic
     * 当消息到达后，会调用 messageArrived
     *
     * 设备发送的消息到达订单，这个方法会被调用
     *
     * @param topic name of the topic on the message was published to
     * @param topic name of the topic on the message was published to
     * @param message the actual message.
     * @throws Exception
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        log.debug("消息到达订单服务:topic:{},message:{}",topic,message);
        //判断消息的topic
        if (topic.equals(MqttConstants.TOPIC_CHARGING_RESULT)) {
            //处理充电结果
            handleChargingResult(message);
        }else if (topic.equals(MqttConstants.TOPIC_CHARGING_PROGRESS)) {
            //处理充电进度
            handleChargingProcess(message);
        }
    }

    /**
     * 处理充电进度
     * @param message
     */
    private void handleChargingProcess(MqttMessage message) {
        log.debug("处理充电进度");
        ChargingProcessDto chargingProcessDto = JsonUtils.fromJson(message.toString(), ChargingProcessDto.class);
        log.debug("消息到达订单服务,转化为充电进度对象:{}",chargingProcessDto);
        if (chargingProcessDto != null) {
            //todo 思考计算价格后 后续的业务逻辑
            //1 调用计价服务计算价格
            log.debug("调用计价服务计算价格入参:{}",chargingProcessDto);
            ChargingProcessVO chargingProcessVO = calculateCost(chargingProcessDto);
            log.debug("调用计价服务计算价格入参:{}-出参:{}",chargingProcessDto,chargingProcessVO);
            //2 推送充电数据给用户
            Integer userId = chargingProcessDto.getUserId();
            log.debug("推送充电数据:{} 给用户:{}",chargingProcessVO,userId);
            sendChargingProcess2User(chargingProcessDto.getUserId(),chargingProcessVO);
            log.debug("推送充电数据:{} 给用户:{} 完成",chargingProcessVO,userId);
            //3 保存充电进度到数据库
            log.debug("保存充电进度:{}，价格数据:{}到ES",chargingProcessDto,chargingProcessVO);
            saveChargingProcess(chargingProcessDto,chargingProcessVO);
            log.debug("保存充电进度:{}，价格数据:{}到ES完成",chargingProcessDto,chargingProcessVO);

            //4 判断设备温度
            // 正常 小于30  继续充电
            // 告警 大于30 小于 50 给用户推送消息，温度过高是否继续充电 让用户选择是否继续;
            // 异常 大于 50度 直接停止充电 给用户推送消息，温度过高设备异常，已经停止充电，不让用户选择，强制停止;

            //5 判断用户余额
            // 采用的方案 <<先充值后充电的业务规则>>
            //为了避免 用户充了10块钱 充电花了50块钱
            //为了避免 用户余额不足
            //每次 设备同步充电进度的时候，计算完本次花费，都去判断 用户余额 是否大于 本次花费，如果大于 继续充，如果小于等于 停止充电
            //给用户发送通知 余额不足 请充值 引导用户到支付页面充值

            //6 判断是否充满
            // 如果没满 继续充
            // 如果满了 设备已经自动停止充了
            // 修改订单状态为 充电完成
            // 修改枪的状态为 空闲 可选
            // 扣除用户的余额 更新用户余额 减去本次充电的花费  保证 订单状态修改充电完成 和 扣除用户余额 全部成功，全部失败 分布式事务的场景
            // 给用户推送消息，充电完成，推送账单
            // 给用户发送优惠券

        }
    }

    /**
     * 保存充电进度
     * @param chargingProcessDto
     * @param chargingProcessVO
     * 类似 普通订单的订单详情 完整的记录
     * 充电订单 记录 从开始充电到充电完成 完整的过程 包括 充电进度 每次的花费 ...
     *
     * 保存数据到哪？
     * 数据库
     * MySql 关系型数据库 事务支持较好 性能相对差
     * Redis 内存数据库 高性能 分布式
     * ElasticSearch  适合搜索 分布式
     * MongoDB 文档型数据库 分布式
     *
     * 充电订单 记录 应该存到 哪个库？
     * 充电进度数据 很多
     *
     *
     *
     */
    private void saveChargingProcess(ChargingProcessDto chargingProcessDto, ChargingProcessVO chargingProcessVO) {
        ChargingProcessPO chargingProcessPO = new ChargingProcessPO();
        //时间戳做 id 设备同步数据的时间 作为id
        chargingProcessPO.setId(System.currentTimeMillis());
        //把设备同步的充电进度的数据 复制到 chargingProcessPO
        BeanUtils.copyProperties(chargingProcessDto,chargingProcessPO);
        // 把 计算价格的结果 复制到 chargingProcessPO
        BeanUtils.copyProperties(chargingProcessVO,chargingProcessPO);
        log.debug("保存充电进度:{}",chargingProcessPO);
        //保存数据到ES
        mqttContext.getChargingProcessESRepository().save(chargingProcessPO);
        log.debug("保存充电进度完成:{}",chargingProcessPO);
    }



    /**
     * 订单服务 接收到 设备给订单服务发送的充电进度
     * 订单计算调用计价服务计算价格
     * 订单 主动 推送 充电进度给用户   （websocket）
     * 推送充电数据给用户
     */
    private void sendChargingProcess2User(Integer userId, ChargingProcessVO chargingProcessVO) {
        //定义 消息对象
        MessageDto<ChargingProcessVO> messageDto = new MessageDto<>();
        //设置消息类型
        messageDto.setState(3); //应该设置为常量 不要直接写数字
        //封装数据
        messageDto.setData(chargingProcessVO);
        //通过 JsonUtils 把 messageDto 转换成json字符串
        String message = JsonUtils.toJson(messageDto);
        //通过 websocket 推送 充电进度给用户
        mqttContext.getWebSocketServer().sendMessage(userId,message);
    }

    /**
     * 调用计价服务计算价格
     */
    private ChargingProcessVO calculateCost(ChargingProcessDto chargingProcessDto) {
        ChargingProcessParam chargingProcessParam = new ChargingProcessParam();
        //把 设备发送充电进度传输对象 chargingProcessDto 复制到 调用计价服务 计算价格接口的 入参 ChargingProcessParam
        BeanUtils.copyProperties(chargingProcessDto, chargingProcessParam);
        //调用计价服务 计算价格
        JsonResult<ChargingProcessVO> calculate = mqttContext.getCostFeignClient().calculate(chargingProcessParam);
        if (calculate != null) {
            return calculate.getData();
        }
        return null;
    }

    /**
     * 处理充电结果
     * @param message
     */
    private void handleChargingResult(MqttMessage message) {
        log.debug("处理充电结果");
        ChargingResultDto chargingResultDto = JsonUtils.fromJson(message.toString(), ChargingResultDto.class);
        log.debug("消息到达订单服务,转化为开始充电结果对象:{}",chargingResultDto);
        if (chargingResultDto != null) {
            //设备返回的开始充电结果
            String result = chargingResultDto.getResult();
            if (MqttConstants.CHARGING_RESULT_SUCCESS.equals(result)) {
                log.debug("订单服务接收到设备《开始充电成功》响应");
                ChargingSuccessPO chargingSuccessPO = new ChargingSuccessPO();
                chargingSuccessPO.setBillId(chargingResultDto.getOrderNo());
                BeanUtils.copyProperties(chargingResultDto,chargingSuccessPO);
                //设置订单的状态为充电中
                chargingSuccessPO.setBillStatus(MqttConstants.ORDER_STATUS_CHARGING_PROCESS);
                log.debug("保存成功订单记录:{}",chargingSuccessPO);
                Integer row = mqttContext.getChargingBillRepository().saveSuccessOrder(chargingSuccessPO);
                log.debug("保存成功订单记录:{},影响行数:{}",chargingSuccessPO,row);
                log.debug("设备会定时的同步充电进度，直到充满");


                String orderNo = chargingResultDto.getOrderNo();
                log.debug("设备收到了订单发送的开始充电指令，设备返回了开始充电成功，创建定时任务，用来检查充电过程中的设备故障,订单号:{}",orderNo);
                try {
                    DeviceCheckJob deviceCheckJob = new DeviceCheckJob(orderNo);
                } catch (Exception e) {
                    log.error("创建设备检查任务失败,订单号:{}",orderNo);
                }
                log.debug("创建定时任务成功，用来检查充电过程中的设备故障,订单号:{}",orderNo);

            }else if (MqttConstants.CHARGING_RESULT_FAIL.equals(result)) {
                log.debug("订单服务接收到设备《开始充电失败》响应");

                ChargingFailPO chargingFailPO = new ChargingFailPO();
                chargingFailPO.setBillId(chargingResultDto.getOrderNo());
                BeanUtils.copyProperties(chargingResultDto,chargingFailPO);
                //记录失败原因
                chargingFailPO.setFailDesc("设备有响应-无法开始充电");
                log.debug("保存失败订单记录:{}",chargingFailPO);
                Integer row = mqttContext.getChargingBillRepository().saveFailOrder(chargingFailPO);
                log.debug("保存失败订单记录:{},影响行数:{}",chargingFailPO,row);
                log.debug("修改枪的状态为故障");
                //调用DeviceFeignClient 修改枪的状态为故障
                //deviceFeignClient.updateGunStatus(chargingResultDto.getGunId(),MqttConstants.GUN_STATUS_FAULT);
                log.debug("通知 充电用户，无法开始充电 请用户更换设备");
                log.debug("可扩展 给充电用户 发送优惠券 表示歉意");
                log.debug("通知 设备管理员，检修设备");
            }else {
                log.error("订单服务接收到设备《开始充电》响应，响应结果不正确");
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        log.debug("deliveryComplete 投递成功");
    }
}