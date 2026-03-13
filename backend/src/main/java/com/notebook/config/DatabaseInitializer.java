package com.notebook.config;

import com.notebook.service.AuthService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;

@Component
public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            String dbPath = datasourceUrl.replace("jdbc:sqlite:", "");
            File dbFile = new File(dbPath);
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            ClassPathResource resource = new ClassPathResource("schema.sql");
            String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            
            String[] statements = sql.split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    jdbcTemplate.execute(trimmed);
                }
            }
            
            initDefaultUser();
            
            log.info("Database initialized successfully");
        } catch (Exception e) {
            log.error("Database initialization failed", e);
        }
    }
    
    private void initDefaultUser() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user WHERE username = 'user'", Integer.class);
            if (count == null || count == 0) {
                String encryptedPassword = AuthService.encryptPassword("123456");
                jdbcTemplate.update(
                    "INSERT INTO user (username, password, nickname) VALUES (?, ?, ?)",
                    "user", encryptedPassword, "默认用户"
                );
                log.info("Default user created");
            }
        } catch (Exception e) {
            log.error("Failed to create default user", e);
        }
    }
}
