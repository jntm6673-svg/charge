package cn.tedu.charging.order.rabbit;

import cn.tedu.charging.order.config.RabbitMQConfiguration;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单消息发送者
 * 给RabbitMQ发送消息
 */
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
        rabbitMQTemplate.convertAndSend(
                RabbitMQConfiguration.EXCHANGE_NAME,
                RabbitMQConfiguration.ROUTING_KEY,message);
        return true;
    }
}
