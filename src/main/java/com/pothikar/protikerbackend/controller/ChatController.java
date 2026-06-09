package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.service.ChatbotService;
import com.pothikar.protikerbackend.service.DocumentService;
import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.entity.ChatSessions;
import com.pothikar.protikerbackend.entity.ChatMessage;
import com.pothikar.protikerbackend.repository.ChatSessionsRepository;
import com.pothikar.protikerbackend.repository.ChatMessageRepository;
import com.pothikar.protikerbackend.repository.UserCaseLogsRepository;
import com.pothikar.protikerbackend.util.SessionAuthHelper;
import com.pothikar.protikerbackend.dto.document.DocumentStatsDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173") // ফ্রন্টএন্ড Vite dev server থেকে CORS অনুমতি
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

    // 💬 ১. এআই চ্যাট এন্ডপয়েন্ট (ইউজার প্রশ্ন করবে, জেমিনি আরএজি ভেক্টর সার্চ করে
    // উত্তর দেবে)
    @PostMapping("/ask")
    public String askAi(@RequestParam String question, @RequestParam Long sessionId, @RequestParam Long userId) {
        return chatbotService.askQuestion(question, sessionId, userId);
    }

    // 📄 ২. পিডিএফ আপলোড এন্ডপয়েন্ট (পোস্টম্যানে form-data তে "file" কী দিয়ে
    // পিডিএফ আপলোড করুন)
    @PostMapping("/upload-pdf")
    public String uploadAndProcessPdf(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "❌ কোনো ফাইল পাওয়া যায়নি! অনুগ্রহ করে একটি পিডিএফ ফাইল আপলোড করুন।";
        }
        chatbotService.processPdfAndStoreEmbeddings(file);
        return "🎉 " + file.getOriginalFilename() + " ফাইলটি সফলভাবে রিড করা হয়েছে এবং ডাটাবেজে সেভ হয়েছে!";
    }

    // 🕒 ৩. চ্যাট সেশনসমূহ রিট্রিভ এন্ডপয়েন্ট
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

    // 📊 ৪. ড্যাশবোর্ড পরিসংখ্যান এন্ডপয়েন্ট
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

    // 💬 ৫. চ্যাট সেশনের মেসেজসমূহ রিট্রিভ এন্ডপয়েন্ট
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
                    // নিরাপত্তা চেক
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