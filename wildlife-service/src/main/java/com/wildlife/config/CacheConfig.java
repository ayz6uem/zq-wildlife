package com.wildlife.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.wildlife.common.constant.CacheConstants;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(CacheConstants.CACHE_MAX_SIZE)
                .expireAfterWrite(CacheConstants.CACHE_EXPIRE_HOURS, TimeUnit.HOURS)
                .recordStats());
        return cacheManager;
    }
}
