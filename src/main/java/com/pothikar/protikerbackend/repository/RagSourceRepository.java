package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.RagSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RagSourceRepository extends JpaRepository<RagSource, Long> {

    /**
     * পাইনকোন থেকে পাওয়া MySQL ID গুলো দিয়ে দ্রুত ব্যাচ ফেচ করার জন্য।
     * Pinecone query → get matching IDs → fetch full text content from MySQL.
     * Generates: SELECT * FROM rag_sources WHERE id IN (?, ?, ...)
     */
    List<RagSource> findByIdIn(List<Long> ids);
}
