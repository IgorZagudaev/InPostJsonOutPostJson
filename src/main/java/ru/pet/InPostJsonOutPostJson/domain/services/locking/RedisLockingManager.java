package ru.pet.InPostJsonOutPostJson.domain.services.locking;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
@Slf4j
public class RedisLockingManager {
    private final RedisTemplate redisTemplate;



    private static final DefaultRedisScript<Long> RELEASE_LOCK_SCRIPT = new DefaultRedisScript<>();
    static {
        RELEASE_LOCK_SCRIPT.setScriptText("""
        -- Логируем для отладки (только в dev-среде!)
        local current = redis.call('get', KEYS[1])
        redis.log(redis.LOG_NOTICE, 'RELEASE_LOCK: key=' .. KEYS[1] ..\s
                                   ', expected_lock_id=' .. ARGV[1] ..\s
                                   ', actual_lock_id=' .. tostring(current))
        --[[
        Этот скрипт пытается безопасно удалить lock-ключ в Redis.
        Условия:
        - Ключ должен существовать.
        - Его значение должно в точности совпадать с переданным lockId.
        ]]
        if redis.call('get', KEYS[1]) == ARGV[1] then
            return redis.call('del', KEYS[1])
        else 
            return 0 
        end
        """);
        RELEASE_LOCK_SCRIPT.setResultType(Long.class);
    }



    public String tryLock(
            String key,
            Duration ttl
    ) {
        String lockKey = "lock:"+key;
        String lockId = UUID.randomUUID().toString();

        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(lockKey, lockId, ttl);
        if (Boolean.TRUE.equals(isLocked)) {
            log.info("Locked has been acquired for key {}, lockId {}", lockKey, lockId);
            return lockId;
        }
        return null;
    }

    public void unlock(String key, String lockId) {
        String lockKey = "lock:" + key;
        log.info("try unlock for key {}, lockId {}", lockKey, lockId);


        Long result = (Long)redisTemplate.execute(RELEASE_LOCK_SCRIPT,
                List.of(lockKey),
                lockId);
        log.info("result = {}",result);

        if (result != null && result ==1L) {
            log.info("lock HAS BEEN released for key {}, lockId {}", lockKey, lockId);
        } else {
            log.info("lock was already released or re-acquired for key {}, lockId {}", lockKey, lockId);
        }
    }
}
