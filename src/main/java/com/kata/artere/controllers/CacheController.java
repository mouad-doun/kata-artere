package com.kata.artere.controllers;

import java.net.URI;
import java.util.Collection;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kata.artere.tools.CacheManager;

@RestController
@RequestMapping("/cache")
public class CacheController {

	@GetMapping
	private ResponseEntity<Collection<Object>> getAllCache() {
		
		Collection<Object> listCache = CacheManager.getAll();
		
		return ResponseEntity.ok(listCache);
	}

	@GetMapping("/{key}")
	private ResponseEntity<Object> getCacheByKey(@PathVariable("key") String key) {
		
		Object cache = CacheManager.get(key);
		
		return ResponseEntity.ok(cache);
	}

	@PostMapping("/{key}")
	private ResponseEntity<Void> addCache(@PathVariable("key") String key, @RequestBody Object content) {
		
		CacheManager.put(key, content);
		
		return ResponseEntity.created(URI.create("/cache/" + key)).build();
	}

	@PutMapping("/{key}")
	private ResponseEntity<Void> updateCache(@PathVariable("key") String key, @RequestBody Object content) {
		
		CacheManager.update(key, content);
		
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{key}")
	private ResponseEntity<Void> deleteCache(@PathVariable("key") String key) {
		
		CacheManager.remove(key);
		
		return ResponseEntity.noContent().build();
	}
}
