package com.pothikar.protikerbackend.service;

import com.pothikar.protikerbackend.entity.LegalCategories;
import com.pothikar.protikerbackend.entity.LibraryArticle;
import com.pothikar.protikerbackend.repository.LegalCategoriesRepository;
import com.pothikar.protikerbackend.repository.LibraryArticleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.enums.Role;
import com.pothikar.protikerbackend.dto.library.SubmitArticleRequest;
import com.pothikar.protikerbackend.dto.library.ReviewArticleRequest;
import java.time.LocalDate;
import java.util.*;

/**
 * LibraryService — Rights Library (অধিকার লাইব্রেরি) business logic.
 * Handles categories, articles, search, and voting.
 */
@Service
public class LibraryService {

    private static final Logger log = LoggerFactory.getLogger(LibraryService.class);

    @Autowired
    private LegalCategoriesRepository categoryRepository;

    @Autowired
    private LibraryArticleRepository articleRepository;

    @Autowired
    private LibraryRAGService libraryRAGService;

    // ══════════════════════════════════════════
    // Categories
    // ══════════════════════════════════════════

    public List<LegalCategories> getAllCategories() {
        List<LegalCategories> categories = categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc();

        // Single batch count query instead of N+1
        List<Object[]> counts = articleRepository.countApprovedGroupedByCategory();
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : counts) {
            countMap.put((String) row[0], (Long) row[1]);
        }
        for (LegalCategories category : categories) {
            category.setArticleCount(countMap.getOrDefault(category.getSlug(), 0L).intValue());
        }
        return categories;
    }

    public Optional<LegalCategories> getCategoryBySlug(String slug) {
        Optional<LegalCategories> opt = categoryRepository.findBySlug(slug);
        opt.ifPresent(category -> {
            long count = articleRepository.countByCategorySlugAndStatus(category.getSlug(), "APPROVED");
            category.setArticleCount((int) count);
        });
        return opt;
    }

    // ══════════════════════════════════════════
    // Combined Home Page Data (single endpoint)
    // ══════════════════════════════════════════

    /**
     * Returns all data needed for the library home page in one call:
     * categories, most-read articles (summary), and recent articles (summary).
     * Article summaries exclude heavy fields (sections, lawsCited) to reduce payload.
     */
    public Map<String, Object> getHomePageData(int mostReadLimit, int recentLimit) {
        Map<String, Object> result = new LinkedHashMap<>();

        // Categories with batch article counts
        result.put("categories", getAllCategories());

        // Most-read article summaries (no sections/lawsCited)
        List<LibraryArticle> mostReadFull = articleRepository.findMostRead();
        result.put("mostRead", mostReadFull.stream()
                .limit(mostReadLimit)
                .map(this::toArticleSummary)
                .toList());

        // Recent article summaries (no sections/lawsCited)
        List<LibraryArticle> recentFull = articleRepository.findByStatusOrderByPublishedAtDesc("APPROVED");
        result.put("recent", recentFull.stream()
                .limit(recentLimit)
                .map(this::toArticleSummary)
                .toList());

        return result;
    }

    /**
     * Strip heavy fields for list views — keeps payload small and fast.
     */
    private Map<String, Object> toArticleSummary(LibraryArticle a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("categorySlug", a.getCategorySlug());
        m.put("slug", a.getSlug());
        m.put("titleBn", a.getTitleBn());
        m.put("difficulty", a.getDifficulty());
        m.put("readTimeMins", a.getReadTimeMins());
        m.put("viewCount", a.getViewCount());
        m.put("avgRating", a.getAvgRating());
        m.put("helpfulCount", a.getHelpfulCount());
        m.put("notHelpfulCount", a.getNotHelpfulCount());
        m.put("publishedAt", a.getPublishedAt());
        m.put("tags", a.getTags());
        m.put("status", a.getStatus());
        // sections and lawsCited intentionally omitted for list views
        // but indicate if article has sections (for "full article" badge)
        m.put("hasSections", a.getSections() != null && !a.getSections().isBlank());
        return m;
    }

    // ══════════════════════════════════════════
    // Articles
    // ══════════════════════════════════════════

    public List<LibraryArticle> getArticlesByCategory(String categorySlug) {
        return articleRepository.findByCategorySlugAndStatusOrderByPublishedAtDesc(categorySlug, "APPROVED");
    }

    @Transactional
    public Optional<LibraryArticle> getArticleDetail(String categorySlug, String articleSlug) {
        Optional<LibraryArticle> opt = articleRepository.findByCategorySlugAndSlug(categorySlug, articleSlug);
        opt.ifPresent(article -> {
            articleRepository.incrementViewCount(article.getId());
            article.setViewCount(article.getViewCount() + 1);
        });
        return opt;
    }

    public List<LibraryArticle> getMostReadArticles(int limit) {
        List<LibraryArticle> all = articleRepository.findMostRead();
        return all.stream().limit(limit).toList();
    }

    public List<LibraryArticle> getRecentArticles(int limit) {
        List<LibraryArticle> all = articleRepository.findByStatusOrderByPublishedAtDesc("APPROVED");
        return all.stream().limit(limit).toList();
    }

    // ══════════════════════════════════════════
    // Search
    // ══════════════════════════════════════════

    public Map<String, Object> searchLibrary(String query) {
        Map<String, Object> result = new LinkedHashMap<>();

        List<LibraryArticle> articles = articleRepository.searchByTitleOrTags(query);
        result.put("articles", articles.stream().limit(6).toList());

        List<LegalCategories> categories = categoryRepository.searchByNameOrDescription(query);
        result.put("categories", categories.stream().limit(4).toList());

        return result;
    }

    // ══════════════════════════════════════════
    // Voting
    // ══════════════════════════════════════════

    @Transactional
    public Map<String, Integer> vote(Long articleId, boolean helpful) {
        Optional<LibraryArticle> opt = articleRepository.findById(articleId);
        if (opt.isEmpty()) {
            throw new NoSuchElementException("Article not found: " + articleId);
        }

        LibraryArticle article = opt.get();
        if (helpful) {
            articleRepository.incrementHelpfulCount(articleId);
            article.setHelpfulCount(article.getHelpfulCount() + 1);
        } else {
            articleRepository.incrementNotHelpfulCount(articleId);
            article.setNotHelpfulCount(article.getNotHelpfulCount() + 1);
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("helpfulCount", article.getHelpfulCount());
        counts.put("notHelpfulCount", article.getNotHelpfulCount());
        return counts;
    }

    // ══════════════════════════════════════════
    // Contribution & Moderation
    // ══════════════════════════════════════════

    @Transactional
    public LibraryArticle submitArticle(User author, SubmitArticleRequest request) {
        if (author.getRole() == Role.CITIZEN) {
            throw new IllegalArgumentException("আর্টিকেল সাবমিট করার অনুমতি নেই।");
        }

        if (categoryRepository.findBySlug(request.getCategorySlug()).isEmpty()) {
            throw new IllegalArgumentException("ভ্যালিড ক্যাটাগরি সিলেক্ট করুন।");
        }

        LibraryArticle article = new LibraryArticle();
        article.setCategorySlug(request.getCategorySlug());
        article.setTitleBn(request.getTitleBn());
        article.setDifficulty(request.getDifficulty());
        article.setReadTimeMins(request.getReadTimeMins() != null ? request.getReadTimeMins() : 5);
        article.setTags(request.getTags());
        article.setLawsCited(request.getLawsCited());
        article.setSections(request.getSections());
        article.setRelatedSlugs(request.getRelatedSlugs());
        article.setAuthor(author);
        article.setStatus("PENDING_REVIEW");
        article.setViewCount(0);
        article.setHelpfulCount(0);
        article.setNotHelpfulCount(0);
        article.setAvgRating(0.0);

        String baseSlug = "student-article-" + UUID.randomUUID().toString().substring(0, 8);
        article.setSlug(baseSlug);

        return articleRepository.save(article);
    }

    public List<LibraryArticle> getArticlesByAuthor(User author) {
        return articleRepository.findByAuthorIdOrderByCreatedAtDesc(author.getId());
    }

    public List<LibraryArticle> getPendingArticles(User reviewer) {
        if (reviewer.getRole() != Role.RESEARCHER) {
            throw new IllegalArgumentException("পেন্ডিং আর্টিকেল দেখার অনুমতি নেই।");
        }
        return articleRepository.findByStatusOrderByCreatedAtDesc("PENDING_REVIEW");
    }

    @Transactional
    public LibraryArticle reviewArticle(Long articleId, ReviewArticleRequest request, User reviewer) {
        if (reviewer.getRole() != Role.RESEARCHER) {
            throw new IllegalArgumentException("আর্টিকেল রিভিউ করার অনুমতি নেই।");
        }

        Optional<LibraryArticle> opt = articleRepository.findById(articleId);
        if (opt.isEmpty()) {
            throw new NoSuchElementException("আর্টিকেলটি পাওয়া যায়নি।");
        }

        LibraryArticle article = opt.get();
        if (!"PENDING_REVIEW".equals(article.getStatus())) {
            throw new IllegalStateException("আর্টিকেলটি রিভিউ করার উপযুক্ত অবস্থায় নেই।");
        }

        if (request.isApprove()) {
            article.setStatus("APPROVED");
            article.setPublishedAt(LocalDate.now());
            article.setRejectionReason(null);
            article = articleRepository.save(article);

            try {
                libraryRAGService.indexArticle(article);
            } catch (Exception e) {
                log.warn("⚠️ RAG indexing failed for student article '{}' on approval: {}", article.getSlug(), e.getMessage());
            }
        } else {
            article.setStatus("REJECTED");
            article.setRejectionReason(request.getRejectionReason());
            article = articleRepository.save(article);
        }

        return article;
    }
}
