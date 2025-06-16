package cn.tedu.charging.user.dao.mapper;


import cn.tedu.charging.user.pojo.po.UserPO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper //不要导入错了，应该导入 org.apache.ibatis.annotations.Mapper;
//UserMapper 继承BaseMapper 后，无需编写 mapper.xml 文件，即可获得 C 创建 R 查询 U 更新 D 删除 功能
public interface UserMapper extends BaseMapper<UserPO> {

    /**
     * 1 通过 在 resources 写 mapper.xml 文件中 写sql语句
     * 2 通过注解 @Select 注解 写sql语句
     * @param id
     * @return
     */
    //@Select("select * from t_user where id = #{id}")
    //UserPO getUserById(Integer id);

}
