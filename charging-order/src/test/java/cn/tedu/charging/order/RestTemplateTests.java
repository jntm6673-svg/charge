package cn.tedu.charging.order;

import cn.tedu.charging.common.pojo.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

/**
 * 测试类 用来测试RestTemplate
 * 单元测试
 */

@Slf4j
@SpringBootTest
public class RestTemplateTests {


    @Autowired
    private RestTemplate restTemplate;


    /**
     * 通过单元测试 测试使用 restTemplate 调用 用户服务 的 用户详情接口 获取用户详情
     *  //1 接口地址 http://localhost:8081/user/detail/{1}
     *  //2 调用方式 GET getForObject. get 表示的是Get请求
     *  //3 入参 用户id
     *  //4 出参 用户详情  JsonResult<UserDetailVO>
     */
    @Test
    public void testRestTemplateGetUserDetail() {
        log.debug("测试开始");
        //我要调用一个接口 我们需要接口的什么信息
        //1 接口地址 http://localhost:8081/user/detail/{1}
        String url = "http://localhost:8080/user/detail/26"; //入参拼接到接口地址
        //2 调用方式 GET getForObject. get 表示的是Get请求 post postForObject
        JsonResult entity = restTemplate.getForObject(url, JsonResult.class);
        //JsonResult 统一返回结果的 响应数据
        Object data = entity.getData();
        log.debug("用户详情:{}",data);
        //3 入参 用户id
        //4 出参 用户详情  JsonResult<UserDetailVO>
    }
}
