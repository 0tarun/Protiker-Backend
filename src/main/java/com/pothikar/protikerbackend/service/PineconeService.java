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
import java.util.List;
import java.util.Map;

/**
 * 🌲 Pinecone Vector DB সার্ভিস
 *
 * Pinecone REST API ব্যবহার করে ভেক্টর upsert এবং similarity query পরিচালনা করে।
 * প্রতিটি ভেক্টরের ID হিসেবে MySQL-এর auto-increment ID ব্যবহার করা হয়,
 * যাতে Pinecone → MySQL ম্যাপিং সরাসরি সম্ভব হয়।
 *
 * API Endpoints:
 * - Upsert: POST {indexHost}/vectors/upsert
 * - Query:  POST {indexHost}/query
 */
@Service
public class PineconeService {

    private static final Logger log = LoggerFactory.getLogger(PineconeService.class);

    @Value("${pinecone.api.key}")
    private String pineconeApiKey;

    @Value("${pinecone.index.host}")
    private String pineconeIndexHost;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Gson gson = new Gson();

    // ──────────────────────────────────────────────────────────────────────
    //  UPSERT — একটি ভেক্টর Pinecone-এ আপলোড/আপডেট করা
    // ──────────────────────────────────────────────────────────────────────

    /**
     * একটি ভেক্টর Pinecone-এ upsert করে।
     *
     * @param id        MySQL auto-increment ID (string হিসেবে, যেমন "50")
     * @param embedding 768-dim float ভেক্টর
     * @param metadata  অতিরিক্ত মেটাডেটা (mysql_id, document_name ইত্যাদি)
     */
    public void upsertVector(String id, List<Float> embedding, Map<String, Object> metadata) {
        String url = pineconeIndexHost + "/vectors/upsert";

        try {
            // একটি ভেক্টর অবজেক্ট তৈরি
            JsonObject vectorObj = new JsonObject();
            vectorObj.addProperty("id", id);
            vectorObj.add("values", gson.toJsonTree(embedding));
            vectorObj.add("metadata", gson.toJsonTree(metadata));

            // Upsert request body: { "vectors": [ {...} ] }
            JsonArray vectorsArray = new JsonArray();
            vectorsArray.add(vectorObj);

            JsonObject requestBody = new JsonObject();
            requestBody.add("vectors", vectorsArray);

            HttpEntity<String> entity = new HttpEntity<>(gson.toJson(requestBody), buildHeaders());

            log.debug("📤 Pinecone-এ ভেক্টর upsert করা হচ্ছে: ID={}", id);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("✅ Pinecone upsert সফল: ID={}", id);
            } else {
                log.warn("⚠️ Pinecone upsert অপ্রত্যাশিত স্ট্যাটাস: {} — Response: {}",
                        response.getStatusCode(), response.getBody());
            }

        } catch (Exception e) {
            log.error("❌ Pinecone upsert ব্যর্থ (ID={}): {}", id, e.getMessage(), e);
            throw new RuntimeException("Pinecone upsert failed for ID=" + id + ": " + e.getMessage(), e);
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    //  BATCH UPSERT — একাধিক ভেক্টর একসাথে Pinecone-এ আপলোড করা
    // ──────────────────────────────────────────────────────────────────────

    /**
     * একাধিক ভেক্টর ব্যাচে Pinecone-এ upsert করে (পারফরম্যান্সের জন্য)।
     * Pinecone একটি upsert call-এ সর্বোচ্চ 100টি ভেক্টর সাপোর্ট করে,
     * তাই এই মেথড অটোমেটিক 100-সাইজের ব্যাচে ভাগ করে পাঠায়।
     *
     * @param vectors VectorUpsertRequest লিস্ট (id, embedding, metadata সহ)
     */
    public void upsertVectorsBatch(List<VectorUpsertRequest> vectors) {
        if (vectors == null || vectors.isEmpty()) {
            log.warn("⚠️ খালি ভেক্টর লিস্ট দিয়ে batch upsert কল করা হয়েছে।");
            return;
        }

        String url = pineconeIndexHost + "/vectors/upsert";
        int batchSize = 100; // Pinecone-এর প্রতি কল সর্বোচ্চ 100 ভেক্টর

        for (int i = 0; i < vectors.size(); i += batchSize) {
            int end = Math.min(i + batchSize, vectors.size());
            List<VectorUpsertRequest> batch = vectors.subList(i, end);

            try {
                JsonArray vectorsArray = new JsonArray();
                for (VectorUpsertRequest v : batch) {
                    JsonObject vectorObj = new JsonObject();
                    vectorObj.addProperty("id", v.id());
                    vectorObj.add("values", gson.toJsonTree(v.embedding()));
                    vectorObj.add("metadata", gson.toJsonTree(v.metadata()));
                    vectorsArray.add(vectorObj);
                }

                JsonObject requestBody = new JsonObject();
                requestBody.add("vectors", vectorsArray);

                HttpEntity<String> entity = new HttpEntity<>(gson.toJson(requestBody), buildHeaders());

                ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

                log.info("✅ Pinecone batch upsert সফল: {} ভেক্টর (batch {}/{})",
                        batch.size(), (i / batchSize) + 1, (int) Math.ceil((double) vectors.size() / batchSize));

            } catch (Exception e) {
                log.error("❌ Pinecone batch upsert ব্যর্থ (batch starting at index {}): {}", i, e.getMessage(), e);
                throw new RuntimeException("Pinecone batch upsert failed: " + e.getMessage(), e);
            }
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    //  QUERY — Pinecone-এ সিমিলারিটি সার্চ করে MySQL ID ফেরত দেওয়া
    // ──────────────────────────────────────────────────────────────────────

    /**
     * একটি query embedding দিয়ে Pinecone-এ সবচেয়ে কাছের (similar) ভেক্টরগুলো খোঁজে।
     *
     * @param queryEmbedding ইউজারের প্রশ্নের 768-dim embedding
     * @param topK           কতগুলো ফলাফল চাই (সাধারণত 3)
     * @return ম্যাচিং MySQL ID গুলোর লিস্ট (Long হিসেবে)
     */
    public List<Long> queryTopK(List<Float> queryEmbedding, int topK) {
        String url = pineconeIndexHost + "/query";

        try {
            // Query request body:
            // {
            //   "vector": [0.1, 0.2, ...],
            //   "topK": 3,
            //   "includeMetadata": true
            // }
            JsonObject requestBody = new JsonObject();
            requestBody.add("vector", gson.toJsonTree(queryEmbedding));
            requestBody.addProperty("topK", topK);
            requestBody.addProperty("includeMetadata", true);

            HttpEntity<String> entity = new HttpEntity<>(gson.toJson(requestBody), buildHeaders());

            log.debug("🔍 Pinecone query করা হচ্ছে, topK={}", topK);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                log.error("❌ Pinecone query ত্রুটি। Status: {}", response.getStatusCode());
                throw new RuntimeException("Pinecone query failed with status: " + response.getStatusCode());
            }

            // Response parsing:
            // {
            //   "matches": [
            //     { "id": "50", "score": 0.95, "metadata": { "mysql_id": 50, ... } },
            //     { "id": "23", "score": 0.89, "metadata": { "mysql_id": 23, ... } }
            //   ]
            // }
            JsonObject responseJson = gson.fromJson(response.getBody(), JsonObject.class);
            JsonArray matches = responseJson.getAsJsonArray("matches");

            List<Long> mysqlIds = new ArrayList<>();
            if (matches != null) {
                for (int i = 0; i < matches.size(); i++) {
                    JsonObject match = matches.get(i).getAsJsonObject();
                    String vectorId = match.get("id").getAsString();
                    float score = match.get("score").getAsFloat();

                    if (score >= 0.65f) {
                        try {
                            Long mysqlId = Long.parseLong(vectorId);
                            mysqlIds.add(mysqlId);
                            log.debug("  🎯 Match #{}: Pinecone ID={}, MySQL ID={}, Score={}", i + 1, vectorId, mysqlId, score);
                        } catch (NumberFormatException e) {
                            log.warn("⚠️ Pinecone ID '{}' কে MySQL ID তে রূপান্তর করা যায়নি, স্কিপ করা হচ্ছে।", vectorId);
                        }
                    } else {
                        log.debug("  ⏭️ Match #{}: Score={} below threshold (0.65), skipping.", i + 1, score);
                    }
                }
            }

            log.info("✅ Pinecone query সম্পন্ন। {} টি ম্যাচ পাওয়া গেছে: {}", mysqlIds.size(), mysqlIds);
            return mysqlIds;

        } catch (Exception e) {
            log.error("❌ Pinecone query ব্যর্থ: {}", e.getMessage(), e);
            throw new RuntimeException("Pinecone query failed: " + e.getMessage(), e);
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    //  HELPER — Common HTTP headers for Pinecone API
    // ──────────────────────────────────────────────────────────────────────

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Api-Key", pineconeApiKey);
        return headers;
    }

    // ──────────────────────────────────────────────────────────────────────
    //  RECORD — Batch upsert-এর জন্য ডেটা ক্লাস
    // ──────────────────────────────────────────────────────────────────────

    /**
     * Batch upsert-এর জন্য একটি ভেক্টর রিকোয়েস্ট।
     *
     * @param id        MySQL auto-increment ID (string)
     * @param embedding 768-dim float ভেক্টর
     * @param metadata  Pinecone মেটাডেটা
     */
    public record VectorUpsertRequest(
            String id,
            List<Float> embedding,
            Map<String, Object> metadata
    ) {}
}
