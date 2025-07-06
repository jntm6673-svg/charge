package cn.tedu.charging.order.feign;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.pojo.param.ChargingProcessParam;
import cn.tedu.charging.common.pojo.vo.ChargingProcessVO;
import cn.tedu.charging.common.pojo.vo.UserDetailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 定义一个接口
 * 用来 通过 feign 调用计价服务
 * feign 服务通信 的另外的一种方式
 * 相对于 RestTemplate 更加的简单
 *
 * @FeignClient(name = "charging-cost")
 * 表示是个一个feign客户端
 * name 表示要调用的服务名称 charging-cost
 * nacos里 注册的用户服务的 服务名称
 */
@FeignClient(name = "charging-cost")
public interface CostFeignClient {

    /**
     * 调用 计价服务的 计算价格接口
     * 调用方式 POST @PostMapping
     * 地址  /cost/calculate
     * 入参 @RequestBody ChargingProcessParam chargingProcessParam
     * 出参 JsonResult<ChargingProcessVO>
     */
    @PostMapping("/cost/calculate")
    JsonResult<ChargingProcessVO> calculate(@RequestBody ChargingProcessParam chargingProcessParam);

}
