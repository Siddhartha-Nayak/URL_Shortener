package com.example.urlshortener.controller;

import com.example.urlshortener.model.UrlRequest;
import com.example.urlshortener.service.UrlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class UrlController {

    private final UrlService service;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/shorten")
    public ResponseEntity<String> shorten(@RequestBody UrlRequest request) {
        String url = request.getUrl();
        try {
            URI uri = URI.create(url);
            if (uri.getHost() == null
                    || !("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))) {
                return ResponseEntity.badRequest().body("Invalid URL");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid URL");
        }

        String code = service.shorten(url);
        return ResponseEntity.ok(baseUrl + "/" + code);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String url = service.getUrl(code);
        if (url == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(302).location(URI.create(url)).build();
    }
}
