package cn.tedu.charging.order.rabbit;


import cn.tedu.charging.order.config.RabbitMQConfiguration;
import cn.tedu.charging.order.dao.repository.ChargingBillRepository;
import cn.tedu.charging.order.pojo.po.ChargingFailPO;
import cn.tedu.charging.order.pojo.po.ChargingSuccessPO;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 参考EMQX
 * mqttClient.setCallback(new MqttConsumer(mqttClient,mqttContext));
 */
@Slf4j
@Component
public class RabbitMQConsumer {


    @Autowired
    private ChargingBillRepository chargingBillRepository;

    /**
     * @RabbitListener 注解指定要监听的队列名称
     * 监听 死信队列 的消费者
     * 接收消息
     * @param
     *
     * - 检查是否有成功订单记录
     * -  如果有成功订单记录
     *    说明 设备在2分钟之内已经返回了 开始充电成功的结果 设备是正常的 开始充电 消息无需处理
     *   <<设备有响应 可以开始充电>>
     * - 如果没有成功订单记录
     * - 检查是否有失败订单记录
     * - 如果有失败订单记录
     * 说明设备在2分钟之内已经返回了 开始充电成功的结果 设备是异常无法开始充电 消息无需处理
     * <<设备有响应 无法开始充电>>
     * -  如果没有失败订单记录
     * 没有成功订单记录 也 没有失败订单记录 说明设备在2分钟之内没有返回 开始充电的结果
     * 订单服务可以判断 <<设备无响应>> 因为2分钟之内没有返回 开始充电结果 保存失败订单记录 失败原因 设备无响应
     */
    @RabbitListener(queues = RabbitMQConfiguration.DEAD_LETTER_QUEUE_NAME)
    public void receive(Message message, Channel channel) {
        try {
            //默认是自动ack,消费者消费到消息后，会自动确认，MQ 就会把消息删除
            //通过配置文件配置 消费者 手动ack 业务处理完后 ack
            String orderNo = new String(message.getBody());
            log.debug("接收到消息：{}",message.getBody());
            ChargingSuccessPO chargingSuccessPO = chargingBillRepository.getSuccessOrderByOrderId(orderNo);
            if (chargingSuccessPO != null) {
                log.debug("设备在2分钟之内已经返回了 开始充电成功的结果 设备是正常的 开始充电 消息无需处理 <<设备有响应 可以开始充电>>  ");
            }else {
                ChargingFailPO chargingFailPO = chargingBillRepository.getFailOrderByOrderId(orderNo);
                if (chargingFailPO != null) {
                    log.debug("设备在2分钟之内已经返回了 开始充电成功的结果 设备是异常无法开始充电 消息无需处理 <<设备有响应 无法开始充电>>  ");
                }else {
                    log.debug("没有成功订单记录 也 没有失败订单记录 说明设备在2分钟之内没有返回 开始充电结果 订单服务可以判断 <<设备无响应>>");

                    chargingFailPO = new ChargingFailPO();
                    chargingFailPO.setBillId(orderNo);
                    chargingFailPO.setFailDesc("设备无响应");
                    log.debug("保存失败订单记录 失败原因 设备无响应:{}",chargingFailPO);
                    Integer row = chargingBillRepository.saveFailOrder(chargingFailPO);
                    log.debug("保存失败订单记录:{},影响行数:{}",chargingFailPO,row);

                    log.debug("修改枪的状态为故障");
                    log.debug("通知 充电用户，无法开始充电 请用户更换设备");
                    log.debug("可扩展 给充电用户 发送优惠券 表示歉意");
                    log.debug("通知 设备管理员，检修设备");
                }
            }
        } catch (Exception e) {
            log.error("订单服务接收到设备《开始充电》响应，处理异常",e);
        }
        //代码走的这里的时候 说明 业务处理完了 可以手动ack
        try {
            channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
