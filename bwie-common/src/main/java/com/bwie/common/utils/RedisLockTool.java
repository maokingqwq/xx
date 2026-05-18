package com.bwie.common.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Redis 分布式锁通用工具类
 * 特性：支持单锁/批量锁、Lua安全解锁、防误删、自动回滚
 */
@Component
public class RedisLockTool {

    /**
     * Redis 操作模板
     */
    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 解锁 Lua 脚本（保证原子性）
     * 逻辑：
     * 1. 判断锁的值是否与当前传入的值一致
     * 2. 一致则删除锁（解锁成功）
     * 3. 不一致则返回 0（解锁失败，防止误删他人锁）
     */
    private static final String UNLOCK_LUA_SCRIPT =
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;

    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setScriptText(UNLOCK_LUA_SCRIPT);
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    // ================================ 基础加锁（所有业务通用） ================================

    /**
     * 尝试加锁（非阻塞，秒级过期）
     * @param lockKey 锁的 key（业务自定义，如 store_order:1001）
     * @param lockValue 锁的 value（使用唯一标识：userId/requestId，防止误删）
     * @param expireSeconds 锁过期时间（秒）
     * @return true=加锁成功 false=加锁失败/异常
     */
    public boolean tryLock(String lockKey, String lockValue, long expireSeconds) {
        return tryLock(lockKey, lockValue, expireSeconds, TimeUnit.SECONDS);
    }

    /**
     * 尝试加锁（支持自定义时间单位）
     * @param lockKey 锁key
     * @param lockValue 锁value
     * @param expire 过期时间
     * @param unit 时间单位
     * @return 加锁结果
     */
    public boolean tryLock(String lockKey, String lockValue, long expire, TimeUnit unit) {
        if (!isValidLockParam(lockKey, lockValue) || expire <= 0 || unit == null) {
            return false;
        }
        try {
            // setIfAbsent = Redis SETNX 命令：key 不存在才设置，存在则不加锁
            return Boolean.TRUE.equals(
                    redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, expire, unit)
            );
        } catch (Exception e) {
            e.printStackTrace();
            // 发生异常返回失败，避免业务阻塞
            return false;
        }
    }

    // ================================ 安全解锁（防止误删） ================================

    /**
     * 释放分布式锁（Lua 原子操作，必须匹配 value 才能删）
     * @param lockKey 锁key
     * @param lockValue 加锁时的value
     * @return true=解锁成功 false=锁不属于当前请求/已过期
     */
    public boolean unLock(String lockKey, String lockValue) {
        if (!isValidLockParam(lockKey, lockValue)) {
            return false;
        }
        try {
            Long result = redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(lockKey), lockValue);
            return result != null && result == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================================ 判断当前是否持有锁 ================================

    /**
     * 判断当前请求是否持有该锁（用于提交前校验）
     * @param lockKey 锁key
     * @param lockValue 锁value
     * @return true=是持有者 false=未持有
     */
    public boolean isOwner(String lockKey, String lockValue) {
        if (!isValidLockParam(lockKey, lockValue)) {
            return false;
        }
        String currentValue = redisTemplate.opsForValue().get(lockKey);
        return lockValue.equals(currentValue);
    }

    // ================================ 批量加锁（专为 EBK 日历批量编辑） ================================

    /**
     * 批量加锁（按 key 顺序加锁，避免不同调用顺序导致竞争混乱）
     * 注意：任意一个锁失败，会自动释放已经加成功的所有锁，保证无残留
     * @param lockKeys 批量锁 key 列表
     * @param lockValue 操作者唯一标识
     * @param expireSeconds 过期时间（秒）
     * @return true=全部加锁成功 false=加锁失败并已自动回滚
     */
    public boolean tryLockBatch(List<String> lockKeys, String lockValue, long expireSeconds) {
        if (CollectionUtils.isEmpty(lockKeys) || !StringUtils.hasText(lockValue) || expireSeconds <= 0) {
            return false;
        }

        List<String> sortedLockKeys = new ArrayList<>(lockKeys);
        Collections.sort(sortedLockKeys);

        List<String> lockedKeys = new ArrayList<>();
        for (String key : sortedLockKeys) {
            if (!StringUtils.hasText(key)) {
                unLockBatch(lockedKeys, lockValue);
                return false;
            }

            boolean lockSuccess = tryLock(key, lockValue, expireSeconds);
            if (!lockSuccess) {
                // 加锁失败 → 立即释放已加成功的锁
                unLockBatch(lockedKeys, lockValue);
                return false;
            }
            lockedKeys.add(key);
        }
        return true;
    }

    /**
     * 批量解锁（批量操作完成后调用）
     * @param lockKeys 批量锁key列表
     * @param lockValue 锁value
     */
    public void unLockBatch(List<String> lockKeys, String lockValue) {
        if (CollectionUtils.isEmpty(lockKeys) || !StringUtils.hasText(lockValue)) {
            return;
        }
        for (String key : lockKeys) {
            if (StringUtils.hasText(key)) {
                unLock(key, lockValue);
            }
        }
    }

    private boolean isValidLockParam(String lockKey, String lockValue) {
        return StringUtils.hasText(lockKey) && StringUtils.hasText(lockValue);
    }
}
