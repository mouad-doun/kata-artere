package com.kata.artere.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Exceptions.NotFoundException;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

public class CacheManagerTest {
	@BeforeEach
    void setup() {
        // On vide le cache avant de lancer les tests
        CacheManager.clear();
    }

    @Test
    void testPutAndGetCache() {
        String key = "1";
        String value = "AAA";

        CacheManager.put(key, value);
        Object cachedValue = CacheManager.get(key);

        assertNotNull(cachedValue);
        assertEquals(value, cachedValue);
    }

    @Test
    void testRemove() {
        String key = "1";
        String value = "AAA";

        CacheManager.put(key, value);
        CacheManager.remove(key);

        Object cachedValue = CacheManager.get(key);
        assertNull(cachedValue);
    }

    @Test
    void testUpdate() {
        String key = "1";
        String initialValue = "AAA";
        String updatedValue = "BBB";

        CacheManager.put(key, initialValue);
        CacheManager.update(key, updatedValue);

        Object cachedValue = CacheManager.get(key);
        assertEquals(updatedValue, cachedValue);
    }

    @Test
    void testUpdateNonExistentKey() {
        String key = "5656";
        assertThrows(NotFoundException.class, () -> {
            CacheManager.update(key, "BBB");
        });
    }

    @Test
    void testGetAll() {
        CacheManager.put("1", "AAA");
        CacheManager.put("2", "BBB");

        Collection<Object> values = CacheManager.getAll();
        assertEquals(2, values.size());
        assertTrue(values.contains("AAA"));
        assertTrue(values.contains("BBB"));
    }

    @Test
    void testExpiration() throws InterruptedException {
    	try {
            String key = "expiringKey";
            String value = "tempValue";

            CacheManager.setExpirationMillis(1000); //Expiry à 1 seconde pour tester
            CacheManager.put(key, value);

            TimeUnit.MILLISECONDS.sleep(1500); //Attendre 1.5 secondes
            
            Object cachedValue = CacheManager.get(key);
            assertNull(cachedValue);
    	} finally {
    		CacheManager.setExpirationMillis(10 * 60 * 1000); //remettre 10 minutes à l'expiration
    	}
    }
}
