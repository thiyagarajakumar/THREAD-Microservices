
package com.thread.searchservice.repository;

import com.thread.searchservice.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SearchHistoryRepository
        extends JpaRepository<SearchHistory, Long> {

    // Get all search history of a particular user
    List<SearchHistory> findByUserIdOrderBySearchedAtDesc(Long userId);

    // Delete one search history record
    void deleteByIdAndUserId(Long id, Long userId);

    // Delete all search history of a particular user
    void deleteByUserId(Long userId);
}
