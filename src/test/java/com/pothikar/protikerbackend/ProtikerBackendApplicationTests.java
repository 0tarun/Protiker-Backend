package com.pothikar.protikerbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;

@SpringBootTest
class ProtikerBackendApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
        System.out.println("=== DUMPING USERS ===");
        List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT id, name, email, role, session_token FROM users");
        for (Map<String, Object> user : users) {
            System.out.println(user);
        }

        System.out.println("=== DUMPING LEGAL CATEGORIES ===");
        List<Map<String, Object>> categories = jdbcTemplate.queryForList("SELECT id, slug, name_bn, icon_key, is_active FROM legal_categories");
        for (Map<String, Object> cat : categories) {
            System.out.println(cat);
        }

        System.out.println("=== DUMPING CHAT SESSIONS ===");
        List<Map<String, Object>> sessions = jdbcTemplate.queryForList("SELECT id, user_id, titel FROM chat_sessions");
        for (Map<String, Object> session : sessions) {
            System.out.println(session);
        }

        System.out.println("=== DUMPING CHAT MESSAGES (LIMIT 10) ===");
        List<Map<String, Object>> messages = jdbcTemplate.queryForList("SELECT id, session_id, sender, content FROM chat_messages LIMIT 10");
        for (Map<String, Object> msg : messages) {
            System.out.println(msg);
        }
    }

}
