package cn.tedu.charging.user.service.impl;

import cn.tedu.charging.common.pojo.JsonResult;
import cn.tedu.charging.common.utils.JsonUtils;
import cn.tedu.charging.user.dao.mapper.UserMapper;
import cn.tedu.charging.user.dao.repository.UserRepository;
import cn.tedu.charging.user.pojo.WxLoginData;
import cn.tedu.charging.user.pojo.param.LoginParam;
import cn.tedu.charging.user.pojo.po.UserPO;
import cn.tedu.charging.common.pojo.vo.UserDetailVO;
import cn.tedu.charging.user.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 *  用户模块的业务层实现类
 *  实现 具体的业务逻辑
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {


    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetailVO detail(Integer id) {
        log.debug("业务层-Service 用户详情,入参:{}",id);
        //根据 ID 去数据库查询用户详情
        UserPO userPO = userMapper.selectById(id);
        UserDetailVO userDetailVO = new UserDetailVO();
        //如果查询结果不为空，将查询结果封装到 UserDetailVO 对象中
        if (userPO != null){
            userDetailVO.setId(userPO.getId());
            userDetailVO.setNickName(userPO.getNickName());
            //不去查询用户车辆的绑定信息了 你们自己去实现 charging_user_vehicle_bind
            //我直接写死了 todo
            userDetailVO.setCarId(666);
        }
        log.debug("业务层-Service 用户详情,入参:{},出参:{}",id,userDetailVO);
        return userDetailVO;
    }

    @Autowired
    private UserRepository userRepository;


    /**
     * 登录
     * @param code
     * @param nickName
     * @return
     *
     * code 获取 openId
     *
     * 微信的唯一标识   用户服务的唯一标识
     * openId        userId
     *
     */
    @Override
    public Integer login(String code,String nickName) {
        log.debug("通过 Code:{}  和微信开发者的信息(AppID AppSecret) 调用微信提供的接口获取openId",code);
        String openId = getOpenIdByCode(code);
        log.debug("通过 Code:{}  和微信开发者的信息(AppID AppSecret) 调用微信提供的接口获取openId:{}",code,openId);

        if (openId != null) {
            //通过 openId 查询数据库 查询用户信息
            UserPO userPO = userRepository.getUserByOpenId(openId);
            //判断用户是否存在
            if (userPO != null) {
                //用户存在 表示用户登录过已经注册过我们的系统 直接返回用户id
                return userPO.getId();
            }else {
                //用户不存在 创建用户
                userPO = new UserPO();
                userPO.setWxOpenId(openId);
                userPO.setNickName(nickName);
                //保存用户信息到 数据库 注册用户
                return userRepository.saveUser(userPO);
            }
        }
        return -1;
    }

    /**
     * appId 替换成你的appId ,应该放到配置文件里
     */
    private String appId = "wxf7546f9b87546078";

    /**
     * 小程序密钥 替换成你的AppSecret  应该放到配置文件里
     */
    private String appSecret = "439f1504f2bf53ae5d3dcbb5657bc7e1";


    @Autowired
    private RestTemplate restTemplate;

    /**
     * 通过code获取openId
     *
     * AppId 微信开发者 在微信开发者中心申请唯一标识
     * AppSecret 微信开发者 在微信开发者中心申请的 AppSecret
     *
     * OpenId 微信用户 在微信平台申请的 的唯一标识
     *
     * 只要你有微信的账号 你就在微信平台有一个唯一openId
     *
     *  微信提供的 https://api.weixin.qq.com/sns/jscode2session 接口
     *  可以通过 code  和 微信开发者的信息(AppID AppSecret) 调用微信提供的接口 获取 openId
     *
     * @param code
     * @return
     */
    private String  getOpenIdByCode(String code) {
        //通过微信的接口地址和appidAppID(小程序ID)和 appSecret AppSecret(小程序密钥)
        String url = "https://api.weixin.qq.com/sns/jscode2session?" +
                "appid=" + appId +
                "&secret=" + appSecret +
                "&js_code=" + code +
                "&grant_type=authorization_code";
        //通过 restTemplate 的 getForObject 方法 get 是GET 方式获取微信接口返回的数据
        String forObject = restTemplate.getForObject(url, String.class);

        WxLoginData wxLoginData = JsonUtils.fromJson(forObject, WxLoginData.class);

        if (wxLoginData != null) {
            return wxLoginData.getOpenid();
        }
        return null;
    }


}
