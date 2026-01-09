package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * @author ChenPi
 * @since 2026/01/08 11:26
 */
@Configuration
@EnableWebSocket // 开启WebSocket支持
public class WebSocketConfig implements WebSocketConfigurer {
    private final MyWebSocketHandler2 myWebSocketHandler2 ;
    private final MyWebSocketInterceptor2 MyWebSocketInterceptor2;

    public WebSocketConfig(MyWebSocketHandler2 myWebSocketHandler2, MyWebSocketInterceptor2 MyWebSocketInterceptor2) {
        this.myWebSocketHandler2 = myWebSocketHandler2;
        this.MyWebSocketInterceptor2 = MyWebSocketInterceptor2;
    }



    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 配置WebSocket地址：ws://localhost:8080/ws
        registry.addHandler(new MyWebSocketHandler(), "/ws")
                .setAllowedOrigins("*") // 允许所有跨域（生产环境可指定域名）
                .addInterceptors(new MyWebSocketInterceptor());//自定义websocket拦截器


        // 配置WebSocket地址：ws://localhost:8080/ws2
        registry.addHandler(myWebSocketHandler2, "/ws2")
                .setAllowedOrigins("*") // 允许所有跨域（生产环境可指定域名）
                .addInterceptors(MyWebSocketInterceptor2);//自定义websocket拦截器

    }


}
