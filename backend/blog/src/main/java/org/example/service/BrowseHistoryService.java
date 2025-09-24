package org.example.service;

import org.example.DTO.BlogDoc;

import java.time.Duration;
import java.util.List;

public interface BrowseHistoryService {

    List<BlogDoc> recentBlogs(Long userId, Duration window, Integer limit);
}