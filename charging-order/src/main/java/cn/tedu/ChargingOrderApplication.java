package cn.tedu;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 *  @EnableFeignClients 开启 feign 客户端
 */
@EnableFeignClients
//@EnableDiscoveryClient
@SpringBootApplication
public class ChargingOrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChargingOrderApplication.class, args);
    }
}