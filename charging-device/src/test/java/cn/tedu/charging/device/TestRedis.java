package cn.tedu.charging.device;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;

import java.util.List;
import java.util.Set;

@SpringBootTest
public class TestRedis {

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     *  *
     *      * redisTemplate.opsForGeo() 操作GEO类型 用来存储位置和位置的计算
     *      * Redis 常用的 5个数据类型 ： String、List、Set、ZSet、Hash
     *      * redisTemplate.opsForHash() 操作HASH类型  存储场站信息 共享 所有的站一个Hash 独享一个站一个hash
     *      * redisTemplate.opsForValue() 操作字符串类型  存储场站信息 独享 一个站一个值
     *      * redisTemplate.opsForZSet() 操作ZSET类型 不重复 能排序 各种的排行榜 销量排行榜 粉丝排行榜 热点排行榜
     *      * redisTemplate.opsForSet() 操作SET类型 不重复  [1,2,3,4]
     *      * redisTemplate.opsForList() 操作LIST类型  [0,3,2,4]
     *      *      简单的消息队列
     *      *          一边放 另一边取
     *      *          左放数据 --> [0] --> 右取数据
     *      *          左取数据 <-- [0] <-- 右放数据
     *      *      简单的栈
     *      *          一边放 同一边取
     *      *             左放数据 -->[0]
     *      *             左取数据 <--[0]
     *      *             [0] <--右放数据
     *      *             [0] -->右取数据
     *      *
     *      *
     */
    @Test
    public void test() {
        SetOperations setOperations = redisTemplate.opsForSet();
        //添加数据
        Long add = setOperations.add("test-set", "1", "2", "3", "4", "5");
        System.out.println(add);
        //"1", "2", "3", "4", "5"
        Long add1 = setOperations.add("test-set", "1", "2");
        System.out.println(add1);
        //"1", "2", "3", "4", "5"


        //删除数据
        Long remove = setOperations.remove("test-set", "1");
        System.out.println(remove);
        //"2", "3", "4", "5"

        //获取数据数量
        Long size = setOperations.size("test-set");
        System.out.println(size);
        //"2", "3", "4", "5"


        //获取数据 弹出 查出来 并且从set 删除
        Object pop = setOperations.pop("test-set");
        System.out.println(pop);
        //"2", "3", "5"

        //获取所有数据
        Set members = setOperations.members("test-set");
        System.out.println(members);
        //"2", "3", "5"

        //判断数据是否存在
        Boolean member = setOperations.isMember("test-set", "1");
        System.out.println(member);
        //"2", "3", "5"

        //获取随机数据 抽奖
        Object o = setOperations.randomMember("test-set");
        System.out.println(o);
        //"2", "3", "5"

        //获取多个随机数据 抽奖 SRANDMEMBER
        List list = setOperations.randomMembers("test-set", 2);
        System.out.println(list);

        //获取多个随机数据 不同 抽奖
        Set set = setOperations.distinctRandomMembers("test-set", 2);
        System.out.println(set);


        //操作多个set 集合的交集
        //test-set  [2, 3, 5]
        //test-set2 [1, 2, 3]
        System.out.println("-------------------------");
        String key1 = "test-set-001";
        String key2 = "test-set-002";
        setOperations.add(key1, "2", "3", "5");
        setOperations.add(key2, "1", "2", "3");

        //获取两个集合的交集 两个set都有的。[2, 3]
        Set intersect = setOperations.intersect(key1, key2);
        System.out.println("intersect" + intersect);

        //获取两个集合的并集。[2, 3, 5, 1]  两个set 加起来 去掉重复
        Set union = setOperations.union(key1, key2);
        System.out.println("union" + union);

        //获取两个集合的差集。[5, 1] 两个不同的
        Set difference = setOperations.difference(key1, key2);
        System.out.println("difference" + difference);

        //setOperations.move("test-set","test-set2","1");



    }
}
