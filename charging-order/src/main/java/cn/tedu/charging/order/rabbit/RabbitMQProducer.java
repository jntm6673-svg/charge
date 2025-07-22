package cn.tedu.charging.order.rabbit;

import cn.tedu.charging.order.config.RabbitMQConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单消息发送者
 * 给RabbitMQ发送消息
 */
@Slf4j
@Component
public class RabbitMQProducer {

    @Autowired
    private RabbitTemplate rabbitMQTemplate;

    /**
     * 发送消息
     * convertAndSend 发送消息 EXCHANGE_NAME 交换机 ROUTING_KEY 路由key message 具体的消息
     * @param message
     *
     */
    public Boolean send(String message) {

        //监听消息发送结果 确认机制
        rabbitMQTemplate.setConfirmCallback((correlationData,ack,cause)->{
            if (ack) {
                //ack 为true 表示消息发送成功 mq 告诉生产者 消息 我已经收到了
                log.debug("消息发送成功");
            }else{
                log.debug("消息发送失败");
                log.debug("失败原因：{}",cause);
                log.debug("重新发送");
            }
        });



        rabbitMQTemplate.convertAndSend(
                RabbitMQConfiguration.EXCHANGE_NAME,
                RabbitMQConfiguration.ROUTING_KEY,message);
        return true;
    }
}
