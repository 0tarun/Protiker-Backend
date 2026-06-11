package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.LibraryArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface LibraryArticleRepository extends JpaRepository<LibraryArticle, Long> {

    List<LibraryArticle> findByCategorySlugAndStatusOrderByPublishedAtDesc(String categorySlug, String status);

    long countByCategorySlugAndStatus(String categorySlug, String status);

    Optional<LibraryArticle> findByCategorySlugAndSlug(String categorySlug, String slug);

    Optional<LibraryArticle> findBySlug(String slug);

    /**
     * Most-read full articles (sections IS NOT NULL) that are APPROVED.
     */
    @Query("SELECT a FROM LibraryArticle a WHERE a.sections IS NOT NULL AND a.status = 'APPROVED' ORDER BY a.viewCount DESC")
    List<LibraryArticle> findMostRead();

    /**
     * Recent APPROVED articles ordered by publishedAt descending.
     */
    List<LibraryArticle> findByStatusOrderByPublishedAtDesc(String status);

    /**
     * Search APPROVED articles by titleBn or tags (case-insensitive LIKE).
     */
    @Query("SELECT a FROM LibraryArticle a WHERE a.status = 'APPROVED' AND (LOWER(a.titleBn) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(a.tags) LIKE LOWER(CONCAT('%',:q,'%')))")
    List<LibraryArticle> searchByTitleOrTags(@Param("q") String query);

    /**
     * Find articles by author ordered by createdAt descending.
     */
    List<LibraryArticle> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    /**
     * Find articles by status ordered by createdAt descending.
     */
    List<LibraryArticle> findByStatusOrderByCreatedAtDesc(String status);

    /**
     * Increment view count atomically.
     */
    @Modifying
    @Transactional
    @Query("UPDATE LibraryArticle a SET a.viewCount = a.viewCount + 1 WHERE a.id = :id")
    void incrementViewCount(@Param("id") Long id);

    /**
     * Increment helpful count atomically.
     */
    @Modifying
    @Transactional
    @Query("UPDATE LibraryArticle a SET a.helpfulCount = a.helpfulCount + 1 WHERE a.id = :id")
    void incrementHelpfulCount(@Param("id") Long id);

    /**
     * Increment not-helpful count atomically.
     */
    @Modifying
    @Transactional
    @Query("UPDATE LibraryArticle a SET a.notHelpfulCount = a.notHelpfulCount + 1 WHERE a.id = :id")
    void incrementNotHelpfulCount(@Param("id") Long id);

    /**
     * Approve legacy articles with empty or null status.
     */
    @Modifying
    @Transactional
    @Query("UPDATE LibraryArticle a SET a.status = 'APPROVED' WHERE a.status = '' OR a.status IS NULL")
    int approveLegacyArticles();

    /**
     * Batch count of APPROVED articles per category slug (single query, no N+1).
     */
    @Query("SELECT a.categorySlug, COUNT(a) FROM LibraryArticle a WHERE a.status = 'APPROVED' GROUP BY a.categorySlug")
    List<Object[]> countApprovedGroupedByCategory();
}
