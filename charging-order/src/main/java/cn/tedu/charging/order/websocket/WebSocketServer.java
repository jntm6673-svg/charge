package cn.tedu.charging.order.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.HashMap;

/**
 * WebSocket服务
 * 用户要想能收到 服务端发送的消息 必须要先建立连接
 * 连接地址  /ws/server/{userId}
 * {userId} 类似 @PathVariable("userId") 表示 哪个用户 要建立连接
 */
@Slf4j
@Component
@ServerEndpoint("/ws/server/{userId}")
public class WebSocketServer {

    /**
     * 静态变量，用来记录当前在线的用户
     */
    private static HashMap<Integer,Session> sessionMap = new HashMap<>();

    /**
     * 用户建立连接
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Integer userId){
        log.debug("用户:{}建立连接",userId);
        //把用户id和session保存起来
        sessionMap.put(userId,session);
    }

    /**
     * 用户断开连接
     */
    @OnClose
    public void onClose(Session session, @PathParam("userId") Integer userId){
        log.debug("用户:{}断开连接",userId);
        //移除用户id和session
        sessionMap.remove(userId);
    }

    /**
     * 用户发生错误
     */
    @OnError
    public void onError(Throwable error){
        log.error("用户发生错误",error);
    }

    /**
     * 用户发送消息
     * 服务端接收到用户发送的消息
     */
    @OnMessage
    public void onMessage(String message){
        log.debug("用户发送消息：{}",message);
    }

    /**
     * 服务器向用户发送消息
     * 通过Session  发送消息
     */
    public void sendMessage(Integer userId,String message){
        log.debug("服务器向用户:{} 发送消息：{}",userId,message);
        //通过用户id 获取用户session
        Session session = sessionMap.get(userId);
        if(session != null){
            try {
                //通过session 发送消息
                session.getAsyncRemote().sendText(message);
            } catch (Exception e) {
                log.error("服务器向用户:{} 发送消息失败：{}",userId,message,e);
            }
        }
    }


}
