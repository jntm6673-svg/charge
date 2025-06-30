package cn.tedu.charging.order.mqtt;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;

/**
 * eqmx 的消费者
 * 用来 消费 设备给emqx发送的消息
 * @Author: goodman
 * @Date: 2025/2/24 21:25
 */
@Slf4j
public class MqttConsumer implements MqttCallbackExtended {

    private MqttClient mqttClient;

    /**
     * 可以通过 构造方法 把容器中的 MqttClient 传递进来
     * MqttConsumer的变量 mqttClient 来接受
     * @param mqttClient
     */
    public MqttConsumer(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }



    /**
     * 连接成功的时候
     * 订单服务和EMQX 连接成功后，会调用 connectComplete
     * @param reconnect If true, the connection was the result of automatic reconnect.
     * @param serverURI The server URI that the connection was made to.
     */
    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        log.debug("connectComplete被调用了  表示订单服务和EMQX连接完成");
        //订单服务在和EMQX连接成功后，通过MqttClient 订阅 设备给订单发送开始充电结果的topic
        String chargingResultTopic = "/topic/charging/result";
        try {
            mqttClient.subscribe(chargingResultTopic);
            log.debug("订单服务成功订阅topic:{}",chargingResultTopic);
        } catch (MqttException e) {
            log.error("订阅topic:{}失败",chargingResultTopic,e);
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
     * 设备发送的消息到达订单，这个方法会被调用
     * @param topic name of the topic on the message was published to
     * @param topic name of the topic on the message was published to
     * @param message the actual message.
     * @throws Exception
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        log.debug("消息到达订单服务:topic:{},message:{}",topic,message);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        log.debug("deliveryComplete 投递成功");
    }
}