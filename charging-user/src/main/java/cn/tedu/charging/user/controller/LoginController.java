package cn.tedu.charging.user.controller;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.user.pojo.param.LoginParam;
import cn.tedu.charging.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/wx")
@RestController
@Api(tags = "登录模块")
public class LoginController {

    @Autowired
    private UserService userService;

    /**
     * 登录接口
     * 通过 用户名 和 密码 登录 获取用户的id
     * @RequestBody 请求体
     */
    @ApiOperation("登录接口")
    @GetMapping("/login") //前端调用接口的方式要和后端接口一致如果不一致 405 错误码  方法不允许
    public JsonResult<Integer> login(String code,String nickName) {
        log.debug("控制层-Controller 登录,入参:code:{},昵称:{}",code,nickName);
        Integer userId = userService.login(code,nickName);
        JsonResult jsonResult = JsonResult.ok(userId);
        log.debug("控制层-Controller 登录,入参:code:{},昵称:{},出参:{}",code,nickName,jsonResult);
        return jsonResult;
    }
}
