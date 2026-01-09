package com.example.demo.config;

import com.example.demo.dto.WsMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MyWebSocketHandler2 extends TextWebSocketHandler {    // 存储所有连接的客户端

    private static final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    private final StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper;

    public MyWebSocketHandler2(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    // 连接成功触发
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);

        Map<String, Object> attributes = session.getAttributes();

        String userName = attributes.get("taskId").toString();


        log.info("✅ 客户端连接成功，当前在线数：" + sessions.size());
    }

    // 接收客户端消息触发
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String msg = message.getPayload();
        log.info("📥 收到客户端消息：" + msg);
        WsMessage wsMessage = new WsMessage();
        try {
            wsMessage = objectMapper.readValue(msg, WsMessage.class);
        } catch (Exception e) {
            log.error("JSON 解析错误：" + e.getMessage());
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        // ✅ 非 HEARTBEAT，直接断开
        if (!"HEARTBEAT".equals(wsMessage.getType())) {
            log.warn("🚫 收到非 HEARTBEAT 消息，主动断开连接，type={}", wsMessage.getType());
            session.close(CloseStatus.NORMAL);
            return;
        }

        // ===== HEARTBEAT =====
        Map<String, Object> attributes = session.getAttributes();
        String taskId = attributes.get("taskId").toString();
        String lockKey = "redis_lock_key:" + taskId;

        Boolean hasKey = stringRedisTemplate.hasKey(lockKey);
        Long currentTtl = stringRedisTemplate.getExpire(lockKey);
        log.info("lockKey={}，当前TTL={}", lockKey, currentTtl);
        if (hasKey) {
            stringRedisTemplate.expire(lockKey, 60, TimeUnit.SECONDS);
            log.info("刷新锁的过期时间");
        }

        // 服务端给客户端发消息
        session.sendMessage(new TextMessage("服务端已收到：" + msg));
    }

    // 连接关闭触发
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        // 删除锁
        Map<String, Object> attributes = session.getAttributes();
        String taskId = attributes.get("taskId").toString();
        String lockKey = "redis_lock_key:" + taskId;
        stringRedisTemplate.delete(lockKey);
        log.info("删除锁 {}", lockKey);
        sessions.remove(session);
        log.info("❌ 客户端断开连接，当前在线数：" + sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("🔥 WebSocket2 传输错误: " + exception.getMessage());
        exception.printStackTrace();
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }
}