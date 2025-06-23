package cn.tedu.charging.device.controller;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.device.pojo.vo.StationVO;
import cn.tedu.charging.device.service.DeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/device")
@Api(tags = "设备模块")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    /**
     * 附近 充电站
     * 入参 todo
     * 出参 充电站的列表 多个充电站
     */
    @ApiOperation("附近充电站")
    @GetMapping("/station/near")
    public JsonResult<List<StationVO>> nearStation() {
        log.debug("控制层-Controller 查询附近充电站");
        List<StationVO> stations  = deviceService.nearStation();
        JsonResult<List<StationVO>> result = JsonResult.ok(stations);
        log.debug("控制层-Controller 查询附近充电站,出参:{}",result);
        return result;
    }
}
