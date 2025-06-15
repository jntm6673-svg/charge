package cn.tedu.charging.user.service.impl;

import cn.tedu.charging.user.pojo.vo.UserDetailVO;
import cn.tedu.charging.user.service.UserService;
import org.springframework.stereotype.Service;

/**
 *  用户模块的业务层实现类
 *  实现 具体的业务逻辑
 */
@Service
public class UserServiceImpl implements UserService {

    @Override
    public UserDetailVO detail(Integer id) {
        UserDetailVO userDetailVO = new UserDetailVO();
        userDetailVO.setId(id);
        userDetailVO.setNickName("Tom");
        return userDetailVO;
    }

}
