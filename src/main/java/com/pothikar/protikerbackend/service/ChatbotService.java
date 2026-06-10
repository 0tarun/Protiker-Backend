package com.pothikar.protikerbackend.service;

import com.pothikar.protikerbackend.entity.RagSource;
import com.pothikar.protikerbackend.repository.RagSourceRepository;
import com.pothikar.protikerbackend.service.PineconeService.VectorUpsertRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 *  chatbot service— Hybrid RAG pipeline
 * Manage three system:
 * 1. MySQL (RagSource) — Preserve external content and metadata
 * 2. Pinecone — সSemantic Vector Search (768-dim embeddings)
 * 3. Gemini — embedding create (text-embedding-004) and chat answer
 * (gemini-2.0-flash)

 * ── PDF upload flow──
 * PDF → Extract Text → Split Chunks → Save to MySQL (get ID) →
 * Generate Embedding via Gemini → Upsert to Pinecone (ID = MySQL ID)

 * ── Question answer flow ──
 * Question → Generate Embedding → Query Pinecone (top-3) →
 * Get MySQL IDs → Fetch Text from MySQL → Pass Context to Gemini Chat → Answer
 */
@Service
public class ChatbotService {

    private static final Logger log = LoggerFactory.getLogger(ChatbotService.class);

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${pinecone.topk:3}")
    private int pineconeTopK;

    @Value("${gemini.chat.model:gemini-2.0-flash}")
    private String geminiChatModel;

    /**
     * fallback model list — Primity model er kota sesh hoyegele aktar por akta kaj korbe
     */
    @Value("${gemini.chat.fallback-models:gemini-2.0-flash-lite,gemini-2.5-flash}")
    private String fallbackModelsConfig;

    @Autowired
    private RagSourceRepository ragSourceRepository;

    @Autowired
    private GeminiEmbeddingService geminiEmbeddingService;

    @Autowired
    private PineconeService pineconeService;

    private final RestTemplate restTemplate = new RestTemplate();

    // ══════════════════════════════════════════════════════════════════════
    // 1. হাইব্রিড রিট্রিভাল — Pinecone সার্চ → MySQL ফেচ
    // ══════════════════════════════════════════════════════════════════════

    /**
     * ইউজারের প্রশ্ন থেকে সবচেয়ে প্রাসঙ্গিক টেক্সট কন্টেন্ট বের করে।
     *
     * ফ্লো:
     * 1. প্রশ্নের embedding তৈরি (Gemini text-embedding-004)
     * 2. Pinecone-এ top-K similarity search
     * 3. ম্যাচিং MySQL ID দিয়ে আসল টেক্সট ফেচ
     *
     * @param question ইউজারের প্রশ্ন
     * @return প্রাসঙ্গিক কন্টেক্সট টেক্সট (একাধিক চাঙ্ক একত্রিত)
     */
    private String retrieveRelevantContext(String question) {
        try {
            // ✅ ধাপ ১: প্রশ্নের embedding তৈরি
            log.info("🔄 প্রশ্নের embedding তৈরি করা হচ্ছে...");
            List<Float> questionEmbedding = geminiEmbeddingService.generateEmbedding(question);

            if (questionEmbedding.isEmpty()) {
                log.warn("⚠️ প্রশ্নের embedding খালি এসেছে। Fallback keyword search ব্যবহার করা হচ্ছে।");
                return fallbackKeywordSearch(question);
            }

            // ✅ ধাপ ২: Pinecone-এ similarity search
            log.info("🔍 Pinecone-এ top-{} similarity search চালানো হচ্ছে...", pineconeTopK);
            List<Long> matchedMySqlIds = pineconeService.queryTopK(questionEmbedding, pineconeTopK);

            if (matchedMySqlIds.isEmpty()) {
                log.warn("⚠️ Pinecone-এ কোনো ম্যাচ পাওয়া যায়নি। Fallback keyword search ব্যবহার করা হচ্ছে।");
                return fallbackKeywordSearch(question);
            }

            // ✅ ধাপ ৩: MySQL থেকে আসল টেক্সট কন্টেন্ট ফেচ (WHERE id IN (...))
            log.info("📥 MySQL থেকে {} টি রেকর্ড ফেচ করা হচ্ছে: IDs={}", matchedMySqlIds.size(), matchedMySqlIds);
            List<RagSource> matchedSources = ragSourceRepository.findByIdIn(matchedMySqlIds);

            if (matchedSources.isEmpty()) {
                log.warn("⚠️ Pinecone ID গুলো MySQL-এ পাওয়া যায়নি। IDs: {}", matchedMySqlIds);
                return fallbackKeywordSearch(question);
            }

            // কন্টেক্সট তৈরি — Pinecone score অনুযায়ী অর্ডার বজায় রাখার জন্য
            // matchedMySqlIds যে ক্রমে এসেছে সেই ক্রমে সাজানো
            Map<Long, RagSource> sourceMap = matchedSources.stream()
                    .collect(Collectors.toMap(RagSource::getId, s -> s));

            StringBuilder contextBuilder = new StringBuilder();
            for (Long id : matchedMySqlIds) {
                RagSource source = sourceMap.get(id);
                if (source != null && source.getContent() != null) {
                    contextBuilder.append("[Document: ").append(source.getDocumentName())
                            .append(" | Chunk: ").append(source.getChunkId())
                            .append("]\n")
                            .append(source.getContent())
                            .append("\n---\n");
                }
            }

            String context = contextBuilder.toString().trim();
            log.info("✅ হাইব্রিড রিট্রিভাল সম্পন্ন। কন্টেক্সটের দৈর্ঘ্য: {} chars, {} টি চাঙ্ক", context.length(),
                    matchedSources.size());
            return context;

        } catch (Exception e) {
            log.error("❌ হাইব্রিড রিট্রিভালে ত্রুটি: {}. Fallback ব্যবহার করা হচ্ছে।", e.getMessage(), e);
            return fallbackKeywordSearch(question);
        }
    }

    /**
     * Fallback: যদি Pinecone বা embedding API কাজ না করে,
     * তাহলে পুরনো keyword matching ব্যবহার করে কন্টেক্সট বের করা হবে।
     */
    private String fallbackKeywordSearch(String question) {
        log.info("🔄 Fallback keyword search চালানো হচ্ছে...");
        List<RagSource> allSources = ragSourceRepository.findAll();
        if (allSources.isEmpty()) {
            return "";
        }

        StringBuilder contextBuilder = new StringBuilder();
        String[] questionWords = question.toLowerCase().split("\\s+");
        int matchCount = 0;

        for (RagSource source : allSources) {
            if (source.getContent() != null) {
                String contentLower = source.getContent().toLowerCase();
                boolean isMatch = false;

                for (String word : questionWords) {
                    if (word.length() > 3 && contentLower.contains(word)) {
                        isMatch = true;
                        break;
                    }
                }

                if (isMatch) {
                    contextBuilder.append(source.getContent()).append("\n---\n");
                    matchCount++;
                    if (matchCount >= 3)
                        break;
                }
            }
        }

        // যদি keyword match ও না পায়, খালি স্ট্রিং রিটার্ন করবে
        if (contextBuilder.length() == 0) {
            return "";
        }

        return contextBuilder.toString().trim();
    }

    // ══════════════════════════════════════════════════════════════════════
    // 2. মেইন চ্যাটবট রেসপন্স — কন্টেক্সট + প্রশ্ন → Gemini Chat
    // ══════════════════════════════════════════════════════════════════════

    /**
     * ইউজারের প্রশ্নের উত্তর দেয়।
     *
     * ফ্লো:
     * 1. হাইব্রিড রিট্রিভাল দিয়ে প্রাসঙ্গিক কন্টেক্সট আনা
     * 2. কন্টেক্সট + প্রশ্ন মিলিয়ে Gemini-2.0-flash-এ পাঠানো
     * 3. AI উত্তর রিটার্ন করা
     *
     * @param question  ইউজারের প্রশ্ন
     * @param sessionId চ্যাট সেশন ID
     * @param userId    ইউজার ID
     * @return AI-এর উত্তর
     */
    public String askQuestion(String question, Long sessionId, Long userId) {
        log.info("💬 নতুন প্রশ্ন পাওয়া গেছে: '{}' (session={}, user={})", question, sessionId, userId);

        // হাইব্রিড রিট্রিভাল (Pinecone → MySQL)
        String context = retrieveRelevantContext(question);
        String finalContext = (context == null || context.trim().isEmpty())
                ? "RAG প্ল্যাটফর্মে কোনো প্রাসঙ্গিক তথ্য পাওয়া যায়নি।"
                : context;

        // মডেল তালিকা তৈরি — প্রাইমারি + ফলব্যাক
        List<String> modelsToTry = new ArrayList<>();
        modelsToTry.add(geminiChatModel);
        if (fallbackModelsConfig != null && !fallbackModelsConfig.isBlank()) {
            for (String fallback : fallbackModelsConfig.split(",")) {
                String trimmed = fallback.trim();
                if (!trimmed.isEmpty() && !trimmed.equals(geminiChatModel)) {
                    modelsToTry.add(trimmed);
                }
            }
        }

        // Exponential backoff retry কনফিগারেশন
        int maxRetriesPerModel = 2;
        long baseDelayMs = 2000; // প্রথম retry-তে 2 সেকেন্ড অপেক্ষা

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String systemInstruction = "তুমি একটি চ্যাটবট। RAG প্ল্যাটফর্মে প্রাসঙ্গিক তথ্য পাওয়া গেলে উত্তরের শুরুতে অবশ্যই প্রীতিজনকভাবে উল্লেখ করবে যে এটি প্ল্যাটফর্মের বা লাইব্রেরির তথ্যের ভিত্তিতে দেওয়া হয়েছে (যেমন: 'আমাদের প্ল্যাটফর্মের তথ্য অনুযায়ী...' বা 'প্রতিকার লাইব্রেরির নিবন্ধ অনুযায়ী...') এবং তথ্যগুলোর উপর ভিত্তি করে গুছিয়ে উত্তর দেবে।\n\n"
                + "RAG প্ল্যাটফর্মে তথ্য না পেলে উত্তরের শুরুতে অবশ্যই বলবে: 'আপনার নিজস্ব প্ল্যাটফর্মে প্রদত্ত উত্তর পাই নাই, তবে আমার নিজস্ব মতামত...' এবং এরপর তোমার নিজের জ্ঞান থেকে উত্তর দেবে।\n\n"
                + "তোমাকে সাহায্য করার জন্য ডাটাবেজের পিডিএফ এবং রাইটস লাইব্রেরি থেকে কিছু আসল অনুচ্ছেদ (Context) দেওয়া হলো। "
                + "যদি এই অনুচ্ছেদে (Context) ইউজারের প্রশ্নের উত্তর বা প্রাসঙ্গিক তথ্য থাকে, তবে সেই তথ্যের ওপর ভিত্তি করে উত্তর দাও। "
                + "কিন্তু যদি এই অনুচ্ছেদে প্রশ্নের কোনো প্রাসঙ্গিক তথ্য না থাকে (অথবা যদি বলা থাকে 'RAG প্ল্যাটফর্মে কোনো প্রাসঙ্গিক তথ্য পাওয়া যায়নি'), তবে অবশ্যই উত্তরের শুরুতে বলবে 'আপনার নিজস্ব প্ল্যাটফর্মে প্রদত্ত উত্তর পাই নাই, তবে আমার নিজস্ব মতামত...' এবং তারপর তোমার নিজের জ্ঞান থেকে উত্তর দেবে।\n\n"
                + "ডাটাবেজ থেকে প্রাপ্ত আসল অনুচ্ছেদসমূহ (Context):\n" + finalContext + "\n\n"
                + "ইউজারের প্রশ্ন: " + question;

        Map<String, Object> textMap = new HashMap<>();
        textMap.put("text", systemInstruction);

        Map<String, Object> partsMap = new HashMap<>();
        partsMap.put("parts", Collections.singletonList(textMap));

        Map<String, Object> contentsMap = new HashMap<>();
        contentsMap.put("contents", Collections.singletonList(partsMap));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(contentsMap, headers);

        // প্রতিটি মডেল ক্রমান্বয়ে চেষ্টা করা হবে (প্রতিটিতে retry সহ)
        for (int modelIdx = 0; modelIdx < modelsToTry.size(); modelIdx++) {
            String currentModel = modelsToTry.get(modelIdx);
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + currentModel
                    + ":generateContent?key=" + geminiApiKey;

            log.info("🤖 মডেল চেষ্টা করা হচ্ছে: {} ({}/{})", currentModel, modelIdx + 1, modelsToTry.size());

            for (int attempt = 1; attempt <= maxRetriesPerModel; attempt++) {
                try {
                    ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

                    List candidates = (List) response.getBody().get("candidates");
                    Map candidate = (Map) candidates.get(0);
                    Map contentMap = (Map) candidate.get("content");
                    List parts = (List) contentMap.get("parts");
                    Map part = (Map) parts.get(0);

                    String answer = (String) part.get("text");
                    log.info("✅ Gemini Chat থেকে উত্তর পাওয়া গেছে। মডেল: {}, দৈর্ঘ্য: {} chars", currentModel,
                            answer.length());
                    return answer;

                } catch (HttpClientErrorException e) {
                    int status = e.getStatusCode().value();

                    if (status == 404) {
                        // মডেল খুঁজে পাওয়া যায়নি — সরাসরি পরবর্তী মডেলে যাও
                        log.warn("⚠️ মডেল '{}' পাওয়া যায়নি (404)। পরবর্তী ফলব্যাক মডেল চেষ্টা করা হবে...",
                                currentModel);
                        break;
                    } else if (status == 429) {
                        // একই মডেলে retry বাকি থাকলে backoff করে retry
                        if (attempt < maxRetriesPerModel) {
                            long delayMs = baseDelayMs * (1L << (attempt - 1)); // 2s, 4s
                            log.warn("⏳ মডেল '{}' rate limit (429)। {} ms পর retry হবে (attempt {}/{})...",
                                    currentModel, delayMs, attempt, maxRetriesPerModel);
                            try {
                                Thread.sleep(delayMs);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                return "দুঃখিত, অনুরোধ বাতিল হয়েছে।";
                            }
                        } else {
                            // এই মডেলের সব retry শেষ — পরবর্তী ফলব্যাক মডেলে যাওয়া হবে
                            log.warn("⚠️ মডেল '{}' এর কোটা শেষ। পরবর্তী ফলব্যাক মডেল চেষ্টা করা হবে...", currentModel);
                            break;
                        }
                    } else {
                        // অন্য HTTP error — সরাসরি ব্যর্থ
                        log.error("❌ Gemini Chat API ত্রুটি (HTTP {}, মডেল: {}): {}",
                                status, currentModel, e.getMessage(), e);
                        return "দুঃখিত, জেমিনি এপিআই কানেকশনে সমস্যা হয়েছে: " + e.getMessage();
                    }
                } catch (Exception e) {
                    log.error("❌ Gemini Chat API ত্রুটি (মডেল: {}): {}", currentModel, e.getMessage(), e);
                    return "দুঃখিত, জেমিনি এপিআই কানেকশনে সমস্যা হয়েছে: " + e.getMessage();
                }
            }
        }

        // সব মডেলের সব retry শেষ
        log.error("❌ সকল Gemini মডেলের ({}) কোটা শেষ হয়ে গেছে।", modelsToTry);
        return "দুঃখিত, জেমিনি এপিআই-এর সকল মডেলের কোটা শেষ হয়ে গেছে। কিছুক্ষণ পর আবার চেষ্টা করুন।";
    }

    // ══════════════════════════════════════════════════════════════════════
    // 3. PDF প্রসেসিং — Parse → MySQL Save → Embed → Pinecone Upsert
    // ══════════════════════════════════════════════════════════════════════

    /**
     * একটি PDF ফাইল প্রসেস করে:
     * 1. PDFBox দিয়ে টেক্সট এক্সট্র্যাক্ট
     * 2. 600-char চাঙ্কে ভাগ
     * 3. প্রতিটি চাঙ্ক MySQL-এ সেভ (auto-increment ID পায়)
     * 4. Gemini API দিয়ে 768-dim embedding তৈরি
     * 5. Pinecone-এ upsert (Vector ID = MySQL ID)
     * 6. MySQL-এ embedding JSON আপডেট
     *
     * @param pdfFile আপলোড করা PDF ফাইল
     */
    public void processPdfAndStoreEmbeddings(MultipartFile pdfFile) {
        String fileName = pdfFile.getOriginalFilename();
        log.info("📂 PDF প্রসেসিং শুরু: {} (size: {} bytes)", fileName, pdfFile.getSize());

        try (InputStream inputStream = pdfFile.getInputStream();
                org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.Loader
                        .loadPDF(inputStream.readAllBytes())) {

            // ── ধাপ ১: PDF থেকে টেক্সট এক্সট্র্যাক্ট ──
            org.apache.pdfbox.text.PDFTextStripper stripper = new org.apache.pdfbox.text.PDFTextStripper();
            String fullText = stripper.getText(document);
            log.info("📄 PDF থেকে এক্সট্র্যাক্ট করা টেক্সটের দৈর্ঘ্য: {} chars", fullText.length());

            // লাইন ব্রেক ঠিক করা
            fullText = fullText.replaceAll("\\r?\\n", " ");

            // ── ধাপ ২: চাঙ্কে ভাগ করা (600 chars) ──
            int chunkSize = 600;
            int chunkCounter = 1;
            int totalChunks = 0;

            // ব্যাচ upsert-এর জন্য ভেক্টর সংগ্রহ করা
            List<VectorUpsertRequest> batchVectors = new ArrayList<>();

            for (int i = 0; i < fullText.length(); i += chunkSize) {
                int end = Math.min(i + chunkSize, fullText.length());
                String chunkText = fullText.substring(i, end).trim();

                // খুব ছোট চাঙ্ক (৫০ char-এর কম) বাদ দেওয়া — এগুলোতে অর্থবহ তথ্য থাকে না
                if (chunkText.length() <= 50) {
                    log.debug("⏭️ ছোট চাঙ্ক স্কিপ করা হচ্ছে (length={})", chunkText.length());
                    chunkCounter++;
                    continue;
                }

                // ── ধাপ ৩: MySQL-এ চাঙ্ক সেভ (auto-increment ID পাওয়ার জন্য) ──
                RagSource ragSource = new RagSource();
                ragSource.setDocumentName(fileName);
                ragSource.setChunkId("chunk-" + chunkCounter);
                ragSource.setContent(chunkText);
                ragSource.setEmbedding("PENDING_EMBEDDING"); // Pinecone upsert-এর পর আপডেট হবে

                ragSource = ragSourceRepository.save(ragSource);
                Long mysqlId = ragSource.getId();

                log.debug("💾 MySQL-এ সেভ হয়েছে: ID={}, chunk={}", mysqlId, "chunk-" + chunkCounter);

                // ── ধাপ ৪: Gemini API দিয়ে embedding তৈরি ──
                try {
                    List<Float> embedding = geminiEmbeddingService.generateEmbedding(chunkText);

                    if (!embedding.isEmpty()) {
                        // ── ধাপ ৫: Pinecone batch-এ যোগ করা ──
                        Map<String, Object> metadata = new HashMap<>();
                        metadata.put("mysql_id", mysqlId);
                        metadata.put("document_name", fileName);
                        metadata.put("chunk_id", "chunk-" + chunkCounter);

                        batchVectors.add(new VectorUpsertRequest(
                                String.valueOf(mysqlId), // Pinecone Vector ID = MySQL ID
                                embedding,
                                metadata));

                        // ── ধাপ ৬: MySQL-এ embedding JSON আপডেট ──
                        ragSource.setEmbedding(embedding.toString());
                        ragSourceRepository.save(ragSource);

                        log.debug("✅ Chunk {} প্রসেস সম্পন্ন (MySQL ID={})", chunkCounter, mysqlId);
                    } else {
                        log.warn("⚠️ Chunk {}-এর embedding খালি। MySQL-এ সেভ হয়েছে কিন্তু Pinecone-এ যাবে না।",
                                chunkCounter);
                    }

                } catch (Exception embeddingError) {
                    // Embedding ব্যর্থ হলেও MySQL-এর ডেটা থাকবে —
                    // পরে re-run করে Pinecone-এ পুশ করা যাবে
                    log.warn("⚠️ Chunk {}-এর embedding তৈরিতে ত্রুটি (MySQL ID={}): {}. পরে retry করা যাবে।",
                            chunkCounter, mysqlId, embeddingError.getMessage());
                }

                totalChunks++;
                chunkCounter++;
            }

            // ── ধাপ ৭: ব্যাচে Pinecone-এ upsert করা ──
            if (!batchVectors.isEmpty()) {
                log.info("📤 Pinecone-এ {} টি ভেক্টর batch upsert করা হচ্ছে...", batchVectors.size());
                pineconeService.upsertVectorsBatch(batchVectors);
                log.info("✅ Pinecone batch upsert সম্পন্ন।");
            } else {
                log.warn("⚠️ কোনো embedding তৈরি হয়নি, তাই Pinecone-এ কিছু পাঠানো হয়নি।");
            }

            log.info("🎉 PDF প্রসেসিং সম্পন্ন! ফাইল: {}, মোট চাঙ্ক: {}, Pinecone-এ upsert: {}",
                    fileName, totalChunks, batchVectors.size());

        } catch (Exception e) {
            log.error("❌ PDF প্রসেস করতে ত্রুটি: {}", e.getMessage(), e);
            throw new RuntimeException("PDF processing failed for " + fileName + ": " + e.getMessage(), e);
        }
    }
}