package com.example.urlshortener.service;

import com.example.urlshortener.entity.UrlEntity;
import com.example.urlshortener.repository.UrlRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UrlService {

    private final UrlRepository repository;

    public UrlService(UrlRepository repository) {
        this.repository = repository;
    }

    public String shorten(String url) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String code = UUID.randomUUID().toString().substring(0, 8);
            UrlEntity entity = new UrlEntity(code, url);
            try {
                repository.saveAndFlush(entity);
                return code;
            } catch (DataIntegrityViolationException e) {
                if (repository.findByShortCode(code).isEmpty()) {
                    throw e;
                }
            }
        }
        throw new IllegalStateException("Unable to generate unique short code");
    }

    public String getUrl(String code) {
        return repository.findByShortCode(code)
                .map(UrlEntity::getOriginalUrl)
                .orElse(null);
    }
}
