package com.eventticket.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    public static final String EVENTS_CACHE = "eventsCache";
    public static final String EVENT_DETAIL_CACHE = "eventDetailCache";
    public static final String CATEGORIES_CACHE = "categoriesCache";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(EVENTS_CACHE, EVENT_DETAIL_CACHE, CATEGORIES_CACHE);
    }
}
