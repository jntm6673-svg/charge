package cn.tedu.charging.user.pojo.vo;

/**
 * 用户详情
 * VO view object
 * 视图对象
 * 页面展示 或者 给接口调用方 返回的数据对象
 */
public class UserDetailVO {

    /**
     * 用户id
     */
    Integer id;

    /**
     * 昵称
     */
    String nickName;

    /**
     * 获取用户id 读方法
     * @return
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置用户id 写方法
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }
}
