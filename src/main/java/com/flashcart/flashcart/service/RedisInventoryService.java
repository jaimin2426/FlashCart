
package com.flashcart.flashcart.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RedisInventoryService {

    private final StringRedisTemplate redisTemplate;

    public RedisInventoryService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Generate Redis key for product stock
    private String getStockKey(Long productId) {
        return "flashcart:product:stock:" + productId;
    }

    // Initialize stock only if it does not already exist
    public void initializeStock(Long productId, Integer stock) {
        String key = getStockKey(productId);

        redisTemplate.opsForValue()
                .setIfAbsent(key, String.valueOf(stock));
    }

    // Update product stock in Redis
    public void updateStock(Long productId, Integer stock) {
        redisTemplate.opsForValue()
                .set(getStockKey(productId), String.valueOf(stock));
    }

    // Delete product stock from Redis
    public void deleteStock(Long productId) {
        redisTemplate.delete(getStockKey(productId));
    }

    // Atomically reserve one unit of stock
    public Long reserveStock(Long productId) {

        String luaScript =
                "local stock = redis.call('GET', KEYS[1]) " +
                        "if not stock then return -1 end " +
                        "if tonumber(stock) <= 0 then return 0 end " +
                        "redis.call('DECR', KEYS[1]) " +
                        "return 1";

        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(Long.class);

        return redisTemplate.execute(
                script,
                List.of(getStockKey(productId))
        );
    }

    // Restore one unit if a purchase operation fails
    public void restoreStock(Long productId) {
        redisTemplate.opsForValue()
                .increment(getStockKey(productId));
    }
}
