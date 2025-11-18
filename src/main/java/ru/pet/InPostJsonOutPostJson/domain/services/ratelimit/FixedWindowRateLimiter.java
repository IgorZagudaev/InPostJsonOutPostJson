package ru.pet.InPostJsonOutPostJson.domain.services.ratelimit;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

@Service
@AllArgsConstructor
public class FixedWindowRateLimiter {

    private final RedisTemplate redisTemplate;

    public boolean allowRequest(
            String clientId,
            int limit,
            Duration windowSize
    ) {
       long windowIndex =  System.currentTimeMillis() / windowSize.toMillis();
       String key = String.format("rate:%s:%s",clientId,windowIndex);

       Long countHits = redisTemplate.opsForValue().increment(key);

       if (countHits!=null && countHits==1) {
           redisTemplate.expire(key,windowSize);
       }


       return countHits != null && countHits<=limit;
    }

}
