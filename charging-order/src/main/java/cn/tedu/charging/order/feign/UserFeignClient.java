package cn.tedu.charging.order.feign;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.pojo.vo.UserDetailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 定义一个接口
 * 用来 通过 feign 调用用户模块
 * feign 服务通信 的另外的一种方式
 * 相对于 RestTemplate 更加的简单
 *
 * @FeignClient(name = "charging-user")
 * 表示是个一个feign客户端
 * name 表示要调用的服务名称 charging-user
 * nacos里 注册的用户服务的 服务名称
 */
@FeignClient(name = "charging-user")
public interface UserFeignClient {

    /**
     * 调用用户服务的 用户详情接口
     * 调用方式 GET @GetMapping
     * 地址  /user/detail/{id}
     * 入参 @PathVariable("id") Integer id
     * 出参 JsonResult<UserDetailVO>
     */
    @GetMapping("/user/detail/{id}")
    JsonResult<UserDetailVO> detail(@PathVariable("id") Integer id);

}
