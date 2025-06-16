package cn.tedu.charging.user.service.impl;

import cn.tedu.charging.user.pojo.param.LoginParam;
import cn.tedu.charging.user.pojo.vo.UserDetailVO;
import cn.tedu.charging.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 *  用户模块的业务层实现类
 *  实现 具体的业务逻辑
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Override
    public UserDetailVO detail(Integer id) {
        log.info("业务层-Service 用户详情,入参:{}",id);
        UserDetailVO userDetailVO = new UserDetailVO();
        userDetailVO.setId(id);
        userDetailVO.setNickName("Tom");
        log.debug("业务层-Service 用户详情,入参:{},出参:{}",id,userDetailVO);
        return userDetailVO;
    }

    @Override
    public Integer login(LoginParam loginParam) {
        log.info("业务层-Service 登录接口,入参:{}",loginParam);
        Integer userId =  666;
        log.debug("业务层-Service 登录接口,入参:{},出参:{}",loginParam,666);
        return userId;
    }

}
