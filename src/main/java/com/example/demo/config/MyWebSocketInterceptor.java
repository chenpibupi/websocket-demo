package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;


public class MyWebSocketInterceptor implements HandshakeInterceptor {


    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        System.out.println("拦截器1...");
        // if (request instanceof ServletServerHttpRequest) {
        //     //从请求头中获取 token
        //     HttpServletRequest httpRequest = ((ServletServerHttpRequest) request).getServletRequest();
        //     HttpServletResponse httpResponse = ((ServletServerHttpResponse) response).getServletResponse();
        //     //vue-native-websocket 携带请求头的方法是 把  token 放入自带的 Sec-WebSocket-Protocol 所以从这获取
        //     String token = httpRequest.getHeader("Sec-WebSocket-Protocol");
        //     //没有 token  不允许连接
        //     if (StringUtils.isEmpty(token)) {
        //         return false;
        //     }
        //     //请求头中带了 Sec-WebSocket-Protocol 要把它放回响应头里
        //     httpResponse.setHeader("Sec-WebSocket-Protocol", token);
        //     //存入 webSocketSession 的 attributes 中
        //     attributes.put("token", token);
        // }
        System.out.println("🚀 握手开始");
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
    }
}
