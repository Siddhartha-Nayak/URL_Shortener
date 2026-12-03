package com.example.urlshortener.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UrlService {

    private final Map<String, String> urls = new ConcurrentHashMap<>();

    public String shorten(String url) {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8);
        } while (urls.putIfAbsent(code, url) != null);
        return code;
    }

    public String getUrl(String code) {
        return urls.get(code);
    }
}
