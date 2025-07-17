package cn.tedu.charging.user.dao.repository.impl;


import cn.tedu.charging.user.dao.mapper.UserMapper;
import cn.tedu.charging.user.dao.repository.UserRepository;
import cn.tedu.charging.user.pojo.po.UserPO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private UserMapper userMapper;


    @Override
    public UserPO getUserByOpenId(String openId) {
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("wx_open_id",openId);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 保存用户信息 并且返回 用户id
     * @param userPO
     * @return
     */
    @Override
    public Integer saveUser(UserPO userPO) {
        //row 表示的是影响行数 对数据库操作的行数 insert update delete 都会对数据库进行操作
        // 操作（insert update delete）成功一行 返回 1
        // 操作（insert update delete）成功两行 返回 2
        log.debug("保存之前:{}",userPO);
        int row = userMapper.insert(userPO);
        log.debug("影响行数:{}",row);
        log.debug("保存之后:{}",userPO);
        //plus 保存成功后，自动填充id 到 userPO
        return userPO.getId();
    }
}
