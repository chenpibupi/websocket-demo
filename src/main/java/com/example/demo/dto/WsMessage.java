package com.example.demo.dto;

import lombok.Data;

@Data
public class WsMessage {

    private String type;

    private Long time;

    private String content;

    private String reason;
}
