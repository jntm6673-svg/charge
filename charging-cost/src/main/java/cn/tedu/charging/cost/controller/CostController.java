package cn.tedu.charging.cost.controller;


import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.cost.service.CostService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/cost")
@RestController
@Api(tags = "计价服务")
public class CostController {


    @Autowired
    private CostService costService;


    /**
     * 计算价格
     * @param chargingProcessParam
     * @return
     */
    @ApiOperation("计算价格")
    @PostMapping("calculate")
    public JsonResult<ChargingProcessVO> calculate(@RequestBody ChargingProcessParam chargingProcessParam) {
        log.debug("计算价格-入参:{}",chargingProcessParam);
        ChargingProcessVO chargingProcessVO = costService.calculateCost(chargingProcessParam);
        JsonResult result = JsonResult.ok(chargingProcessVO);
        log.debug("计算价格-入参:{},出参:{}",chargingProcessParam,result);
        return result;
    }

}
