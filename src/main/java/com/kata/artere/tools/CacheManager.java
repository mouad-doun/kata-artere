package com.kata.artere.tools;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import Exceptions.NotFoundException;

public class CacheManager {
	private final static ConcurrentHashMap<String, CacheValue> cache = new ConcurrentHashMap<String, CacheValue>();
    private static long expirationMillis  = 10 * 60 * 1000; // Cache expire dans 10 minutes
    
    private static class CacheValue {
        private final Object value;
        private final long expiryTime;
        
        private final static ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor();
        
        static {
            // Lance le nettoyage chaque minute
            cleaner.scheduleAtFixedRate(() -> {
                long now = System.currentTimeMillis();
                for (Map.Entry<String, CacheValue> entry : cache.entrySet()) {
                    if (entry.getValue().getExpiryTime() < now) {
                        cache.remove(entry.getKey());
                    }
                }
            }, 1, 1, TimeUnit.MINUTES);
        }
        
        CacheValue(Object value, long expiryTime) {
            this.value = value;
            this.expiryTime = expiryTime;
        }

        public Object getValue() {
            return value;
        }

        public long getExpiryTime() {
            return expiryTime;
        }
    }
    
	public static void put(String key, Object value) {
		long expiry = System.currentTimeMillis() + expirationMillis;
        cache.put(key, new CacheValue(value, expiry));
	}

	public static Object get(String key) {
		CacheValue cv = cache.get(key);
        if (cv == null) return null;
        if (System.currentTimeMillis() > cv.getExpiryTime()) {
            cache.remove(key);
            return null;
        }
        return cv.getValue();
	}

	public static Collection<Object> getAll() {
		long now = System.currentTimeMillis();
        cache.entrySet().removeIf(entry -> entry.getValue().getExpiryTime() < now);
        return cache.values().stream()
                .map(CacheValue::getValue)
                .toList();
	}

	public static void remove(String key) {
		cache.remove(key);
	}
	
	public static void clear() {
	    cache.clear();
	}
	
	public static void update(String key, Object value) {
		CacheValue current = cache.get(key);
        if (current == null || System.currentTimeMillis() > current.getExpiryTime()) {
            throw new NotFoundException("Key '" + key + "' does not exist or has expired.");
        }
        long expiry = System.currentTimeMillis() + expirationMillis;
        cache.put(key, new CacheValue(value, expiry));
    }
	
	
	//Cette méthode est là juste pour la phase des tests
	public static void setExpirationMillis(long millis) {
        expirationMillis = millis;
    }
}
