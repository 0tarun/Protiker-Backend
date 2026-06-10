package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.service.ChatbotService;
import com.pothikar.protikerbackend.service.DocumentService;
import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.entity.ChatSessions;
import com.pothikar.protikerbackend.entity.ChatMessage;
import com.pothikar.protikerbackend.repository.ChatSessionsRepository;
import com.pothikar.protikerbackend.repository.ChatMessageRepository;
import com.pothikar.protikerbackend.repository.UserCaseLogsRepository;
import com.pothikar.protikerbackend.repository.UserRepository;
import com.pothikar.protikerbackend.util.SessionAuthHelper;
import com.pothikar.protikerbackend.dto.document.DocumentStatsDto;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173") // Frontend Vite dev server theke CORS request
public class ChatController {

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private ChatSessionsRepository chatSessionsRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserCaseLogsRepository userCaseLogsRepository;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private SessionAuthHelper sessionAuthHelper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    //Ai chatbot endpoint (user question then jemini search on vector databased)
    @PostMapping("/ask")
    public String askAi(
            @RequestParam String question,
            @RequestParam Long sessionId,
            @RequestParam Long userId,
            HttpServletRequest request) {

        Long resolvedUserId = userId;
        Optional<User> resolvedUserOpt = sessionAuthHelper.resolveUser(request);
        if (resolvedUserOpt.isPresent()) {
            resolvedUserId = resolvedUserOpt.get().getId();
        }

        String answer = chatbotService.askQuestion(question, sessionId, resolvedUserId);

        // If the user is logged in (resolvedUserId > 0), save the chat messages to the database
        if (resolvedUserId != null && resolvedUserId > 0) {
            try {
                boolean sessionExists = chatSessionsRepository.existsById(sessionId);
                if (!sessionExists) {
                    // Insert session using JdbcTemplate to avoid Hibernate detached-merge issue with manual IDs
                    jdbcTemplate.update(
                        "INSERT INTO chat_sessions (id, user_id, titel, language, session_status, created_at, update_at, id_saved) VALUES (?, ?, ?, ?, ?, NOW(), NOW(), ?)",
                        sessionId,
                        resolvedUserId,
                        question.length() > 50 ? question.substring(0, 47) + "..." : question,
                        "BN",
                        "ACTIVE",
                        false
                    );
                } else {
                    // Update updatedAt timestamp of the session
                    jdbcTemplate.update(
                        "UPDATE chat_sessions SET update_at = NOW() WHERE id = ?",
                        sessionId
                    );
                }

                // Save user message
                jdbcTemplate.update(
                    "INSERT INTO chat_messages (session_id, sender, input_mode, content, is_flagged, created_at) VALUES (?, ?, ?, ?, ?, NOW())",
                    sessionId,
                    "USER",
                    "text",
                    question,
                    false
                );

                // Save Proti message
                jdbcTemplate.update(
                    "INSERT INTO chat_messages (session_id, sender, input_mode, content, is_flagged, created_at) VALUES (?, ?, ?, ?, ?, NOW())",
                    sessionId,
                    "PROTI",
                    "text",
                    answer,
                    false
                );
            } catch (Exception e) {
                System.err.println("Error saving chat history: " + e.getMessage());
                e.printStackTrace();
            }
        }

        return answer;
    }


    // PDF upload end point (post from postman)
    @PostMapping("/upload-pdf")
    public String uploadAndProcessPdf(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "! There is no file found. Try again.";
        }
        chatbotService.processPdfAndStoreEmbeddings(file);
        return " " + file.getOriginalFilename() + " File was read successfully and saved it databased";
    }


   // Chat Sessions Retrieve Endpoint
    @GetMapping("/sessions")
    public ResponseEntity<?> getUserSessions(HttpServletRequest request) {
        return sessionAuthHelper.resolveUser(request)
                .map(user -> {
                    List<ChatSessions> sessions = chatSessionsRepository.findByUserOrderByUpdatedAtDesc(user);
                    List<Map<String, Object>> responseList = new ArrayList<>();
                    for (ChatSessions s : sessions) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", s.getId());
                        map.put("category", s.getCategory() != null ? s.getCategory().getNameBn() : "সাধারণ");
                        map.put("severity", s.getSeverity() != null ? s.getSeverity() : "serious");
                        
                        // severity indicators
                        String severity = s.getSeverity() != null ? s.getSeverity() : "serious";
                        if ("urgent".equals(severity)) {
                            map.put("severityIconBg", "#FCEBEB");
                            map.put("severityIconColor", "#E24B4A");
                            map.put("tagBg", "#FCEBEB");
                            map.put("tagColor", "#A32D2D");
                        } else if ("moderate".equals(severity)) {
                            map.put("severityIconBg", "#E1F5EE");
                            map.put("severityIconColor", "#1D9E75");
                            map.put("tagBg", "#E1F5EE");
                            map.put("tagColor", "#0F6E56");
                        } else if ("low".equals(severity)) {
                            map.put("severityIconBg", "#E6F1FB");
                            map.put("severityIconColor", "#378ADD");
                            map.put("tagBg", "#E6F1FB");
                            map.put("tagColor", "#185FA5");
                        } else {
                            // serious
                            map.put("severityIconBg", "#FAEEDA");
                            map.put("severityIconColor", "#EF9F27");
                            map.put("tagBg", "#FAEEDA");
                            map.put("tagColor", "#854F0B");
                        }

                        // preview text (last user or proti message content)
                        List<ChatMessage> messages = chatMessageRepository.findBySessionOrderByIdAsc(s);
                        String preview = "কথোপকথন শুরু হয়েছে।";
                        if (!messages.isEmpty()) {
                            preview = messages.get(messages.size() - 1).getContent();
                            if (preview.length() > 60) {
                                preview = preview.substring(0, 57) + "...";
                            }
                        }
                        map.put("preview", preview);
                        
                        // date
                        map.put("date", s.getUpdatedAt() != null ? s.getUpdatedAt().toString() : "");
                        map.put("messages", messages.size() + "টি বার্তা");
                        responseList.add(map);
                    }
                    return ResponseEntity.ok(responseList);
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

     //Dashboard Statistics Endpoint
    @GetMapping("/stats")
    public ResponseEntity<?> getUserStats(HttpServletRequest request) {
        return sessionAuthHelper.resolveUser(request)
                .map(user -> {
                    long totalSessions = chatSessionsRepository.countByUser(user);
                    long savedCases = userCaseLogsRepository.countByUser(user);
                    
                    long totalDocuments = 0;
                    try {
                        DocumentStatsDto docStats = documentService.getUserDocumentStats(user);
                        totalDocuments = docStats.getTotalDocs();
                    } catch (Exception e) {
                        // ignore
                    }

                    long daysActive = 1;
                    if (user.getCreatedAt() != null) {
                        daysActive = java.time.temporal.ChronoUnit.DAYS.between(user.getCreatedAt(), java.time.LocalDateTime.now()) + 1;
                    }

                    Map<String, Object> statsMap = new HashMap<>();
                    statsMap.put("totalSessions", totalSessions);
                    statsMap.put("totalDocuments", totalDocuments);
                    statsMap.put("savedCases", savedCases);
                    statsMap.put("daysActive", daysActive);

                    return ResponseEntity.ok(statsMap);
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    //  Chat session messages retrieve endpoint
    @GetMapping("/session/{sessionId}/messages")
    public ResponseEntity<?> getSessionMessages(@PathVariable Long sessionId, HttpServletRequest request) {
        return sessionAuthHelper.resolveUser(request)
                .map(user -> {
                    Optional<ChatSessions> optSession = chatSessionsRepository.findById(sessionId);
                    if (optSession.isEmpty()) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                                "success", false,
                                "message", "সেশন পাওয়া যায়নি।"
                        ));
                    }
                    ChatSessions session = optSession.get();
                    // security check
                    if (session.getUser() != null && !session.getUser().getId().equals(user.getId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                                "success", false,
                                "message", "এই সেশন অ্যাক্সেস করার অনুমতি আপনার নেই।"
                        ));
                    }

                    List<ChatMessage> messages = chatMessageRepository.findBySessionOrderByIdAsc(session);
                    List<Map<String, Object>> responseList = new ArrayList<>();
                    for (ChatMessage m : messages) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("messageId", m.getId().toString());
                        map.put("content", m.getContent());
                        
                        String structuredJsonStr = m.getStructuredJson();
                        boolean isStructured = (structuredJsonStr != null && !structuredJsonStr.trim().isEmpty());
                        map.put("messageType", isStructured ? "structured" : "clarification");
                        
                        if (isStructured) {
                            try {
                                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                                map.put("structuredJson", mapper.readTree(structuredJsonStr));
                            } catch (Exception ex) {
                                map.put("structuredJson", null);
                            }
                        } else {
                            map.put("structuredJson", null);
                        }
                        
                        map.put("sender", m.getSender().name().toLowerCase());
                        map.put("timestamp", m.getCreatedAt());
                        responseList.add(map);
                    }
                    return ResponseEntity.ok(responseList);
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}