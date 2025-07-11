package cn.tedu.charging.order.mqtt;


import cn.tedu.charging.order.dao.mapper.ChargingFailMapper;
import cn.tedu.charging.order.dao.mapper.ChargingSuccessMapper;
import cn.tedu.charging.order.dao.repository.ChargingBillRepository;
import cn.tedu.charging.order.dao.repository.ChargingProcessESRepository;
import cn.tedu.charging.order.feign.CostFeignClient;
import cn.tedu.charging.order.websocket.WebSocketServer;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Data
@Component
public class MqttContext {

    //@Autowired
    //private ChargingSuccessMapper chargingSuccessMapper;

    //@Autowired
    //private ChargingFailMapper chargingFailMapper;

    @Autowired
    private ChargingBillRepository chargingBillRepository;


    @Autowired
    private CostFeignClient costFeignClient;

    @Autowired
    private WebSocketServer webSocketServer;

    @Autowired
    private ChargingProcessESRepository chargingProcessESRepository;
}
