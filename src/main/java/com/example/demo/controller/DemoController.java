package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ChenPi
 * @since 2026/01/09 10:49
 */
@RestController
@RequestMapping("/demo")
@Slf4j
@RequiredArgsConstructor
public class DemoController {

    private final StringRedisTemplate stringRedisTemplate;

    @GetMapping("/{id}")
    public String hasLock(@PathVariable("id") String id) {
        String lockKey = "redis_lock_key:" + id;
        Boolean hasKey = stringRedisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(hasKey)) {
            log.info("锁存在，可进行操作");
            return "锁存在，可进行操作";
        } else {
            log.info("锁不存在，禁止操作");
            return "锁不存在，禁止操作";
        }
    }
}
