package org.example.controller;

import lombok.Data;
import org.example.DTO.BlogDoc;
import org.example.entity.R;
import org.example.pojo.User;
import org.example.recommend.KeywordRecommendationGenerator;
import org.example.security.SecurityUser;
import org.example.service.BrowseHistoryService;
import org.example.utils.RUtils;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SuggestionController {

    private final BrowseHistoryService historyService;
    private final KeywordRecommendationGenerator generator;

    public SuggestionController(BrowseHistoryService historyService,
                                KeywordRecommendationGenerator generator) {
        this.historyService = historyService;
        this.generator = generator;
    }

    @GetMapping("/suggest")
    public R<List<String>> suggest(Authentication authentication,
                                  @RequestParam(defaultValue = "7")  int days,
                                  @RequestParam(defaultValue = "100") int limit,
                                  @RequestParam(defaultValue = "10") int size) {

        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser su)) {
            throw new RuntimeException("Unauthorized");   // 或返回全站热门
        }

        var userId   = su.getUser().getId();
        var docs     = historyService.recentBlogs(userId, Duration.ofDays(days), limit);
        var keywords = generator.generate(docs, size);

        // suggestionService.saveUserKeywords(userId, keywords); // 如需持久化

        return RUtils.success(keywords);
    }
}
