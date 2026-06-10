package com.pothikar.protikerbackend.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pothikar.protikerbackend.entity.LibraryArticle;
import com.pothikar.protikerbackend.entity.RagSource;
import com.pothikar.protikerbackend.repository.RagSourceRepository;
import com.pothikar.protikerbackend.service.PineconeService.VectorUpsertRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * LibraryRAGService — Indexes Rights Library article sections into
 * the RAG pipeline (MySQL RagSource + Pinecone) so the AI chatbot
 * (Proti) can retrieve library content as context when answering
 * user questions.
 */
@Service
public class LibraryRAGService {

    private static final Logger log = LoggerFactory.getLogger(LibraryRAGService.class);
    private final Gson gson = new Gson();

    @Autowired
    private RagSourceRepository ragSourceRepository;

    @Autowired
    private GeminiEmbeddingService geminiEmbeddingService;

    @Autowired
    private PineconeService pineconeService;

    /**
     * Index all sections of a full article into the RAG pipeline.
     * Skips stub articles (sections == null).
     *
     * For each section:
     * 1. Build searchable text from heading + content + checklist + steps
     * 2. Save to MySQL (RagSource)
     * 3. Generate Gemini embedding (768-dim)
     * 4. Upsert to Pinecone
     */
    public void indexArticle(LibraryArticle article) {
        if (article.getSections() == null || article.getSections().isBlank()) {
            log.debug("⏭️ Stub article skipped for RAG indexing: {}", article.getSlug());
            return;
        }

        log.info("📚 RAG indexing started for article: {} ({})", article.getTitleBn(), article.getSlug());

        try {
            JsonArray sectionsArray = gson.fromJson(article.getSections(), JsonArray.class);
            List<VectorUpsertRequest> batchVectors = new ArrayList<>();

            for (JsonElement element : sectionsArray) {
                JsonObject section = element.getAsJsonObject();
                String sectionId = section.has("id") ? section.get("id").getAsString() : "unknown";
                String heading = section.has("heading") ? section.get("heading").getAsString() : "";

                // Build searchable text from all content types in the section
                String searchableText = buildSearchableText(section, heading, article.getTitleBn());

                if (searchableText.length() < 30) {
                    log.debug("⏭️ Section '{}' too short, skipping", sectionId);
                    continue;
                }

                String chunkId = article.getSlug() + "-" + sectionId;
                String sourceUrl = "/library/" + article.getCategorySlug() + "/" + article.getSlug() + "#" + sectionId;

                // Check if already indexed (by chunkId in documentName pattern)
                // We use documentName + chunkId as the dedup key
                RagSource ragSource = new RagSource();
                ragSource.setDocumentName("[Library] " + article.getTitleBn());
                ragSource.setChunkId(chunkId);
                ragSource.setContent(searchableText);
                ragSource.setSourceUrl(sourceUrl);
                ragSource.setEmbedding("PENDING_EMBEDDING");

                ragSource = ragSourceRepository.save(ragSource);
                Long mysqlId = ragSource.getId();

                log.debug("💾 RagSource saved: ID={}, chunk={}", mysqlId, chunkId);

                // Generate embedding via Gemini
                try {
                    List<Float> embedding = geminiEmbeddingService.generateEmbedding(searchableText);

                    if (!embedding.isEmpty()) {
                        // Prepare Pinecone metadata
                        Map<String, Object> metadata = new HashMap<>();
                        metadata.put("mysql_id", mysqlId);
                        metadata.put("document_name", "[Library] " + article.getTitleBn());
                        metadata.put("chunk_id", chunkId);
                        metadata.put("source_url", sourceUrl);

                        batchVectors.add(new VectorUpsertRequest(
                                String.valueOf(mysqlId),
                                embedding,
                                metadata
                        ));

                        // Update MySQL with embedding
                        ragSource.setEmbedding(embedding.toString());
                        ragSourceRepository.save(ragSource);

                        log.debug("✅ Section '{}' embedded successfully (MySQL ID={})", sectionId, mysqlId);
                    } else {
                        log.warn("⚠️ Empty embedding for section '{}'. Saved to MySQL but not Pinecone.", sectionId);
                    }
                } catch (Exception embeddingError) {
                    log.warn("⚠️ Embedding failed for section '{}' (MySQL ID={}): {}. Can retry later.",
                            sectionId, mysqlId, embeddingError.getMessage());
                }
            }

            // Batch upsert all vectors to Pinecone
            if (!batchVectors.isEmpty()) {
                log.info("📤 Upserting {} vectors to Pinecone for article: {}", batchVectors.size(), article.getSlug());
                pineconeService.upsertVectorsBatch(batchVectors);
                log.info("✅ Pinecone batch upsert complete for article: {}", article.getSlug());
            }

            log.info("🎉 RAG indexing complete for article: {} ({} sections indexed)",
                    article.getSlug(), batchVectors.size());

        } catch (Exception e) {
            log.error("❌ RAG indexing failed for article {}: {}", article.getSlug(), e.getMessage(), e);
        }
    }

    /**
     * Build searchable text from a section's various content types.
     */
    private String buildSearchableText(JsonObject section, String heading, String articleTitle) {
        StringBuilder sb = new StringBuilder();
        sb.append("প্রবন্ধ: ").append(articleTitle).append("\n");
        sb.append("বিভাগ: ").append(heading).append("\n\n");

        // Plain content
        if (section.has("content") && !section.get("content").isJsonNull()) {
            sb.append(section.get("content").getAsString()).append("\n");
        }

        // Checklist items
        if (section.has("checklist") && section.get("checklist").isJsonArray()) {
            for (JsonElement item : section.getAsJsonArray("checklist")) {
                sb.append("• ").append(item.getAsString()).append("\n");
            }
        }

        // Steps
        if (section.has("steps") && section.get("steps").isJsonArray()) {
            int step = 1;
            for (JsonElement item : section.getAsJsonArray("steps")) {
                sb.append(step++).append(". ").append(item.getAsString()).append("\n");
            }
        }

        // Offices
        if (section.has("offices") && section.get("offices").isJsonArray()) {
            for (JsonElement item : section.getAsJsonArray("offices")) {
                JsonObject office = item.getAsJsonObject();
                if (office.has("name")) sb.append("অফিস: ").append(office.get("name").getAsString());
                if (office.has("address")) sb.append(" — ").append(office.get("address").getAsString());
                if (office.has("note")) sb.append(" (").append(office.get("note").getAsString()).append(")");
                sb.append("\n");
            }
        }

        // Free aid contacts
        if (section.has("aids") && section.get("aids").isJsonArray()) {
            for (JsonElement item : section.getAsJsonArray("aids")) {
                JsonObject aid = item.getAsJsonObject();
                if (aid.has("name")) sb.append("সহায়তা: ").append(aid.get("name").getAsString());
                if (aid.has("contact")) sb.append(" — ").append(aid.get("contact").getAsString());
                sb.append("\n");
            }
        }

        // Law tags
        if (section.has("law_tags") && section.get("law_tags").isJsonArray()) {
            for (JsonElement item : section.getAsJsonArray("law_tags")) {
                JsonObject law = item.getAsJsonObject();
                if (law.has("name")) sb.append("আইন: ").append(law.get("name").getAsString());
                if (law.has("section")) sb.append(" ").append(law.get("section").getAsString());
                sb.append("\n");
            }
        }

        return sb.toString().trim();
    }
}
