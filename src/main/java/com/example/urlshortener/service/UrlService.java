package com.example.urlshortener.service;

import com.example.urlshortener.entity.UrlEntity;
import com.example.urlshortener.repository.UrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlService {

    private final UrlRepository repository;

    public UrlService(UrlRepository repository) {
        this.repository = repository;
    }

    /**
     * 1. Insert the URL -> PostgreSQL assigns an auto-increment id.
     * 2. Encode that id in Base62 -> unique short code (e.g. 125 -> "21").
     * Ids are unique, so codes are unique: no collisions, no retries.
     */
    @Transactional
    public String shorten(String url) {
        UrlEntity entity = repository.saveAndFlush(new UrlEntity(url));
        String code = Base62.encode(entity.getId());
        entity.setShortCode(code);
        return code;
    }

    @Transactional(readOnly = true)
    public String getUrl(String code) {
        return repository.findByShortCode(code)
                .map(UrlEntity::getOriginalUrl)
                .orElse(null);
    }
}
