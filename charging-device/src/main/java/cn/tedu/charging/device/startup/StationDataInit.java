package cn.tedu.charging.device.startup;

import cn.tedu.charging.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 缓存预热
 * 在项目启动的时候
 * 从数据库查询 场站信息
 * 保存到 Redis的GEO中
 **/
@Slf4j
@Component
public class StationDataInit implements ApplicationRunner {

    @Autowired
    private DeviceService deviceService;

    /**
     * 项目启动的时候 会调用run方法
     * @param args
     * @throws Exception
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.debug("缓存预热开始...");
        //1 从数据库查询场站信息
        //2 保存场站信息到Redis的GEO中
        deviceService.initStationData();
        log.debug("缓存预热完成...");
    }
}
