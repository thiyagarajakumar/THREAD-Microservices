package com.thread.searchservice.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class FullTextIndexInitializer {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public FullTextIndexInitializer(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ensureFullTextIndex() {
        try (Connection conn = dataSource.getConnection()) {
            String dbProduct = conn.getMetaData().getDatabaseProductName();
            if (dbProduct == null || !dbProduct.toLowerCase().contains("mysql")) {
                return;
            }
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.STATISTICS " +
                    "WHERE table_schema = DATABASE() AND table_name = 'search_documents' " +
                    "AND index_name = 'idx_search_title_content'",
                    Integer.class
            );
            if (count != null && count == 0) {
                jdbcTemplate.execute(
                        "ALTER TABLE search_documents ADD FULLTEXT INDEX idx_search_title_content (title, content)"
                );
            }
        } catch (Exception ex) {
            System.err.println("FullTextIndexInitializer skipped/failed: " + ex.getMessage());
        }
    }
}
