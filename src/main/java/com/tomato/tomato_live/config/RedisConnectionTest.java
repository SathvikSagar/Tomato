package com.tomato.tomato_live.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisConnectionTest implements CommandLineRunner {

    private final StringRedisTemplate redisTemplate;

    public RedisConnectionTest(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) {

        redisTemplate.opsForValue().set("tomato:test", "Redis Connected!");

        String result = redisTemplate.opsForValue().get("tomato:test");

        System.out.println("================================");
        System.out.println("REDIS TEST: " + result);
        System.out.println("================================");
    }
}