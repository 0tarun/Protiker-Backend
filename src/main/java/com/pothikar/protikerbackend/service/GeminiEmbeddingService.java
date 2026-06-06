package com.pothikar.protikerbackend.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 🧠 জেমিনি Embedding সার্ভিস
 *
 * Google Gemini text-embedding-004 মডেল ব্যবহার করে টেক্সটকে
 * 768-ডাইমেনশনের ভেক্টর এমবেডিংয়ে রূপান্তর করে।
 *
 * ব্যবহার:
 * - PDF চাঙ্ক আপলোডের সময় প্রতিটি চাঙ্কের embedding তৈরি করতে
 * - ইউজারের প্রশ্নের embedding তৈরি করে Pinecone-এ সার্চ করতে
 */
@Service
public class GeminiEmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(GeminiEmbeddingService.class);

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${embedding.model:gemini-embedding-001}")
    private String embeddingModel;

    @Value("${embedding.dimension:768}")
    private int embeddingDimension;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Gson gson = new Gson();

    /**
     * একটি টেক্সট ইনপুট নিয়ে Gemini API থেকে 768-dim embedding ভেক্টর রিটার্ন করে।
     *
     * @param text এমবেড করার জন্য টেক্সট (চাঙ্ক বা প্রশ্ন)
     * @return 768টি float মানের লিস্ট (embedding vector)
     * @throws RuntimeException যদি API কল ব্যর্থ হয়
     */
    public List<Float> generateEmbedding(String text) {
        if (text == null || text.isBlank()) {
            log.warn("⚠️ খালি বা null টেক্সট দিয়ে embedding তৈরির চেষ্টা করা হয়েছে। শূন্য ভেক্টর রিটার্ন করা হচ্ছে।");
            return Collections.emptyList();
        }

        // Gemini Embedding API endpoint
        String url = String.format(
                "https://generativelanguage.googleapis.com/v1beta/models/%s:embedContent?key=%s",
                embeddingModel, geminiApiKey
        );

        try {
            // Request body তৈরি:
            // {
            //   "model": "models/gemini-embedding-001",
            //   "content": { "parts": [{ "text": "..." }] },
            //   "outputDimensionality": 768  ← Pinecone index-এর dimension-এর সাথে মিলানো
            // }
            JsonObject textPart = new JsonObject();
            textPart.addProperty("text", text);

            JsonArray partsArray = new JsonArray();
            partsArray.add(textPart);

            JsonObject contentObj = new JsonObject();
            contentObj.add("parts", partsArray);

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", "models/" + embeddingModel);
            requestBody.add("content", contentObj);
            // 🔑 outputDimensionality সেট করা — gemini-embedding-001 ডিফল্টে 3072 দেয়,
            // কিন্তু Pinecone index 768-dim, তাই API-কে বলতে হবে 768 দিতে
            requestBody.addProperty("outputDimensionality", embeddingDimension);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(gson.toJson(requestBody), headers);

            log.debug("📡 Gemini Embedding API কল করা হচ্ছে, টেক্সটের দৈর্ঘ্য: {} chars", text.length());

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                log.error("❌ Gemini Embedding API ত্রুটি। Status: {}", response.getStatusCode());
                throw new RuntimeException("Gemini Embedding API returned status: " + response.getStatusCode());
            }

            // Response parsing:
            // {
            //   "embedding": {
            //     "values": [0.0123, -0.0456, ...]  ← 768 floats
            //   }
            // }
            JsonObject responseJson = gson.fromJson(response.getBody(), JsonObject.class);
            JsonObject embeddingObj = responseJson.getAsJsonObject("embedding");
            JsonArray valuesArray = embeddingObj.getAsJsonArray("values");

            List<Float> embeddingValues = new ArrayList<>(valuesArray.size());
            for (int i = 0; i < valuesArray.size(); i++) {
                embeddingValues.add(valuesArray.get(i).getAsFloat());
            }

            log.info("✅ Embedding সফলভাবে তৈরি হয়েছে। Dimension: {}", embeddingValues.size());
            return embeddingValues;

        } catch (Exception e) {
            log.error("❌ Gemini Embedding তৈরিতে ব্যর্থ: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate embedding via Gemini API: " + e.getMessage(), e);
        }
    }
}
