package cn.tedu.charging.order.rabbit;


import cn.tedu.charging.order.config.RabbitMQConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 参考EMQX
 * mqttClient.setCallback(new MqttConsumer(mqttClient,mqttContext));
 */
@Slf4j
@Component
public class RabbitMQConsumer {

    /**
     * @RabbitListener 注解指定要监听的队列名称
     * 监听死信队列的消费者
     * 接收消息
     * @param message
     */
    @RabbitListener(queues = RabbitMQConfiguration.DEAD_LETTER_QUEUE_NAME)
    public void receive(String message) {
        log.debug("接收到消息：{}",message);
    }

}
