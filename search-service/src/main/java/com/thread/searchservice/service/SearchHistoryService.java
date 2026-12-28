
package com.thread.searchservice.service;
import org.springframework.transaction.annotation.Transactional;
import com.thread.searchservice.entity.SearchHistory;
import com.thread.searchservice.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;

    public SearchHistoryService(
            SearchHistoryRepository searchHistoryRepository) {
        this.searchHistoryRepository = searchHistoryRepository;
    }

    // Save a user's search query
    public SearchHistory saveSearch(Long userId, String query) {

        SearchHistory history = new SearchHistory(userId, query);

        return searchHistoryRepository.save(history);
    }

    // Get user's search history
    public List<SearchHistory> getSearchHistory(Long userId) {

        return searchHistoryRepository
                .findByUserIdOrderBySearchedAtDesc(userId);
    }

    
@Transactional
public void deleteSearchHistory(Long id, Long userId) {

    searchHistoryRepository.deleteByIdAndUserId(id, userId);
}


@Transactional
public void clearSearchHistory(Long userId) {

    searchHistoryRepository.deleteByUserId(userId);
}
}
