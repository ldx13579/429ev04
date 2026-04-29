package com.cropscience.service;

import com.cropscience.entity.SearchHistory;
import com.cropscience.repository.SearchHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchHistoryService {
    
    private final SearchHistoryRepository searchHistoryRepository;
    
    public List<SearchHistory> getPopularSearches() {
        return searchHistoryRepository.findTop10ByOrderBySearchCountDesc();
    }
    
    public List<SearchHistory> getRecentPopularSearches(int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        return searchHistoryRepository.findRecentPopularSearches(startTime);
    }
    
    public List<SearchHistory> getUserSearchHistory(String userId) {
        return searchHistoryRepository.findByUserIdOrderByLastSearchedAtDesc(userId);
    }
    
    @Transactional
    public void recordSearch(String keyword, String userId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        
        SearchHistory history = searchHistoryRepository.findByKeywordAndUserId(keyword, userId)
                .orElseGet(() -> {
                    SearchHistory newHistory = new SearchHistory();
                    newHistory.setKeyword(keyword);
                    newHistory.setUserId(userId);
                    return newHistory;
                });
        
        history.setSearchCount(history.getSearchCount() + 1);
        history.setLastSearchedAt(LocalDateTime.now());
        
        searchHistoryRepository.save(history);
    }
    
    @Transactional
    public void deleteSearchHistory(Long id) {
        searchHistoryRepository.deleteById(id);
    }
}
