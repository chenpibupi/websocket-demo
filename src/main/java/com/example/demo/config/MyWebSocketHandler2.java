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

    private static final String ATTR_LOCKED = "LOCKED";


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

        //
        Map<String, Object> attributes = session.getAttributes();
        String taskId = attributes.get("taskId").toString();
        String lockKey = "redis_lock_key:" + taskId;

        switch (wsMessage.getType()) {

            case "LOCK":
                Boolean success = stringRedisTemplate.opsForValue()
                        .setIfAbsent(lockKey, session.getId(), 60, TimeUnit.SECONDS);

                if (!Boolean.TRUE.equals(success)) {
                    session.sendMessage(new TextMessage(
                            "{\"type\":\"LOCK_FAIL\",\"reason\":\"TASK_LOCKED\"}"
                    ));
                    session.close(CloseStatus.NORMAL);
                    log.warn("锁获取失败 lockKey={}", lockKey);
                    return;
                }

                session.getAttributes().put(ATTR_LOCKED, true);
                session.sendMessage(new TextMessage(
                        "{\"type\":\"LOCK_OK\",\"expire\":60}"
                ));
                log.info("锁获取成功 lockKey={}", lockKey);
                break;

            case "HEARTBEAT":
                if (!Boolean.TRUE.equals(session.getAttributes().get(ATTR_LOCKED))) {
                    session.close(CloseStatus.POLICY_VIOLATION);
                    return;
                }

                // todo 使用 lua脚本确保原子性
                if (!stringRedisTemplate.hasKey(lockKey)) {
                    session.close(CloseStatus.POLICY_VIOLATION);
                    return;
                }
                Long currentTtl = stringRedisTemplate.getExpire(lockKey);
                log.info("lockKey={}，当前TTL={}", lockKey, currentTtl);
                stringRedisTemplate.expire(lockKey, 60, TimeUnit.SECONDS);
                session.sendMessage(new TextMessage("{\"type\":\"PONG\"}"));
                break;

            case "RELEASE":
                releaseLock(taskId);
                session.close(CloseStatus.NORMAL);
                break;

            default:
                session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    // 连接关闭触发
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        // 删除锁
        String taskId = session.getAttributes().get("taskId").toString();
        releaseLock(taskId);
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

    private void releaseLock(String taskId) {
        String lockKey = "redis_lock_key:" + taskId;
        stringRedisTemplate.delete(lockKey);
        log.info("删除锁 {}", lockKey);
    }
}