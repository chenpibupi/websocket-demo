package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MyWebSocketInterceptor2 implements HandshakeInterceptor {


    private final StringRedisTemplate stringRedisTemplate;

    public MyWebSocketInterceptor2(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        log.info("拦截器2...");
        if (request instanceof ServletServerHttpRequest) {
            //从请求头中获取 token
            HttpServletRequest httpRequest = ((ServletServerHttpRequest) request).getServletRequest();
            HttpServletResponse httpResponse = ((ServletServerHttpResponse) response).getServletResponse();


            String taskId = httpRequest.getParameter("taskId");
            attributes.put("taskId", taskId);

            // Redis锁
            String lockKey = "redis_lock_key:" + taskId;
            Boolean success = stringRedisTemplate.opsForValue()
                    .setIfAbsent(lockKey, "1", 60, TimeUnit.SECONDS);
            boolean equals = Boolean.TRUE.equals(success);

            if (!equals) {
                log.error("获取锁失败");
                return false;
            }
            log.info("获取锁成功" + lockKey);

        }
        log.info("🚀 握手开始前");
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        log.info("🚀 握手结束");
    }
}
