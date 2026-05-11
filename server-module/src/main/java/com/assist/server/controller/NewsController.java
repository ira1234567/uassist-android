package com.assist.server.controller;

import com.assist.server.model.News;
import com.assist.server.model.dto.FirebaseUserPrincipal;
import com.assist.server.repo.NewsRepository;
import com.assist.server.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {
    private final NewsService newsService;

    @GetMapping
    public ResponseEntity<List<News>> getNews(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) authentication.getPrincipal();

        List<News> news = newsService.getNewsForUser(principal.uid(), date);

        return ResponseEntity.ok(news);
    }
}
