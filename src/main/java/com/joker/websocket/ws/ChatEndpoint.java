package com.joker.websocket.ws;

import com.alibaba.fastjson.JSON;
import com.joker.websocket.config.GetHttpSessionConfig;
import com.joker.websocket.utils.MessageUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import com.joker.websocket.ws.pojo.Message;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/chat",configurator = GetHttpSessionConfig.class)
@Component
public class ChatEndpoint {

    private static final Map<String,Session> onlineUsers = new ConcurrentHashMap<>();

    private HttpSession httpSession;

    /**
     * 建立websocket连接后，被调用
     * @param session
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
            String user = (String) this.httpSession.getAttribute("user");
            System.out.println("用户上线: " + user);
            onlineUsers.put(user, session);
            String message = MessageUtils.getMessage(true, null, getFriends());
            broadcastAllUsers(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Set getFriends(){
        Set<String> set = onlineUsers.keySet();
        return set;
    }

    private void broadcastAllUsers(String message){
        try {
            //遍历map集合
            Set<Map.Entry<String, Session>> entries = onlineUsers.entrySet();
            for (Map.Entry<String, Session> entry : entries) {
                //获取到所有用户对应的session对象
                Session session = entry.getValue();
                //发送消息
                session.getBasicRemote().sendText(message);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 浏览器发送消息到服务端，该方法被调用
     *
     * 张三-->李四
     * @param message
     */
    @OnMessage
    public void onMessage(String message) {
        try {
            //将消息推送给指定用户
            Message msg = JSON.parseObject(message,Message.class);
            //获取 消息接收方的用户名
            String toName = msg.getToName();
            String mess = msg.getMessage();
            //获取消息接收方用户对象的session对象
            Session session = onlineUsers.get(toName);
            if (session == null) {
                System.out.println("目标用户 " + toName + " 不在线");
                return;
            }
            String user = (String) this.httpSession.getAttribute("user");
            String msg1 = MessageUtils.getMessage(false,user,mess);
            session.getBasicRemote().sendText(msg1);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 断开websocket连接后，被调用
     * @param session
     */
    @OnClose
    public void onClose(Session session) {
        try {
            String user = (String) this.httpSession.getAttribute("user");
            System.out.println("用户下线: " + user);
            onlineUsers.remove(user);
            String message = MessageUtils.getMessage(true, null, getFriends());
            broadcastAllUsers(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
