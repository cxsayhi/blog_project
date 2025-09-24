package org.example.service.Impl;

import org.example.DTO.BlogDoc;
import org.example.mapper.BrowseHistoryMapper;
import org.example.service.BrowseHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    private final BrowseHistoryMapper mapper;

    public BrowseHistoryServiceImpl(BrowseHistoryMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BlogDoc> recentBlogs(Long userId, Duration window, Integer limit) {
        LocalDateTime since = LocalDateTime.now().minus(window);
        return mapper.selectRecentBlogs(userId, since, limit);
    }
}
