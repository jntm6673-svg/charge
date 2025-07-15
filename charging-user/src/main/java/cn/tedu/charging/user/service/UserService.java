package cn.tedu.charging.user.service;

import cn.tedu.charging.user.pojo.param.LoginParam;
import cn.tedu.charging.common.pojo.vo.UserDetailVO;

/**
 * 用户服务的业务层接口
 * 定义方法 方法的入参 和 出参 不关心具体的实现
 */
public interface UserService {
    /**
     * 用户详情
     * @param id
     * @return
     */
    UserDetailVO detail(Integer id);

    Integer login(String code,String nickName);
}
