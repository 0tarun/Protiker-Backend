package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173") // ফ্রন্টএন্ড Vite dev server থেকে CORS অনুমতি
public class ChatController {

    @Autowired
    private ChatbotService chatbotService;

    // 💬 ১. এআই চ্যাট এন্ডপয়েন্ট (ইউজার প্রশ্ন করবে, জেমিনি আরএজি ভেক্টর সার্চ করে উত্তর দেবে)
    @PostMapping("/ask")
    public String askAi(@RequestParam String question, @RequestParam Long sessionId, @RequestParam Long userId) {
        return chatbotService.askQuestion(question, sessionId, userId);
    }

    // 📄 ২. পিডিএফ আপলোড এন্ডপয়েন্ট (পোস্টম্যানে form-data তে "file" কী দিয়ে পিডিএফ আপলোড করুন)
    @PostMapping("/upload-pdf")
    public String uploadAndProcessPdf(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "❌ কোনো ফাইল পাওয়া যায়নি! অনুগ্রহ করে একটি পিডিএফ ফাইল আপলোড করুন।";
        }
        chatbotService.processPdfAndStoreEmbeddings(file);
        return "🎉 " + file.getOriginalFilename() + " ফাইলটি সফলভাবে রিড করা হয়েছে এবং ডাটাবেজে সেভ হয়েছে!";
    }
}