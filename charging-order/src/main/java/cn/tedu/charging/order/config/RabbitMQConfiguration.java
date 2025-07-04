package cn.tedu.charging.order.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ 配置类
 */
@Configuration
public class RabbitMQConfiguration {

    /**
     * 队列名称
     */
    public static final String QUEUE_NAME = "charging-order-queue";

    /**
     * 交换机名称
     */
    public static final String EXCHANGE_NAME = "charging-order-exchange";

    /**
     * 路由键名称
     */
    public static final String ROUTING_KEY = "charging-order-routing-key";



    /**
     * 死信队列名称
     */
    public static final String DEAD_LETTER_QUEUE_NAME = "dead-letter-charging-order-queue";

    /**
     * 交换机名称
     */
    public static final String DEAD_LETTER_EXCHANGE_NAME = "dead-letter-charging-order-exchange";

    /**
     * 路由键名称
     */
    public static final String DEAD_LETTER_ROUTING_KEY = "dead-letter-charging-order-routing-key";





    /**
     * 声明一个队列
     */
    @Bean
    public Queue queue() {
        //是否持久化
        boolean durable = true;
        //是否独占队列
        boolean exclusive = false;
        //自动删除队列
        boolean autoDelete = false;
        //设置参数
        //设置队列消息的生存时间为2分钟，消息只会在消息队列存活2分钟
        Integer ttl = 2 * 60 * 1000;
        Map<String, Object> args = new HashMap<>();
        //设置队列消息的生存时间为2分钟
        args.put("x-message-ttl", ttl);
        //设置队列的死信队列
        args.put("x-dead-letter-exchange", RabbitMQConfiguration.DEAD_LETTER_EXCHANGE_NAME);
        args.put("x-dead-letter-routing-key", RabbitMQConfiguration.DEAD_LETTER_ROUTING_KEY);
        return new Queue(QUEUE_NAME, durable,exclusive,autoDelete,args);
    }

    /**
     * 声明一个队列
     */
    @Bean
    public Queue deadLetterQueue() {
        //是否持久化
        boolean durable = true;
        //是否独占队列
        boolean exclusive = false;
        //自动删除队列
        boolean autoDelete = false;
        //设置参数
        return new Queue(DEAD_LETTER_QUEUE_NAME, durable,exclusive,autoDelete,null);
    }

    /**
     * 创建一个死信交换机
     */
    @Bean
    public DirectExchange exchange() {
        //是否持久化
        boolean durable = true;
        //是否自动删除
        boolean autoDelete = false;
        return new DirectExchange(EXCHANGE_NAME, durable, autoDelete);
    }

    /**
     * 创建一个死信交换机
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        //是否持久化
        boolean durable = true;
        //是否自动删除
        boolean autoDelete = false;
        return new DirectExchange(DEAD_LETTER_EXCHANGE_NAME, durable, autoDelete);
    }

    /**
     * 绑定队列和交换机 通过 路由键
     * @return
     */
    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(queue()).to(exchange()).with(ROUTING_KEY);
    }

    /**
     * 绑定死信队列和死信交换机 通过 死信路由键
     * @return
     */
    @Bean
    public Binding deadLetterOrderBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DEAD_LETTER_ROUTING_KEY);
    }

}
