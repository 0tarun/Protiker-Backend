package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.entity.LegalCategories;
import com.pothikar.protikerbackend.entity.LibraryArticle;
import com.pothikar.protikerbackend.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.dto.library.SubmitArticleRequest;
import com.pothikar.protikerbackend.dto.library.ReviewArticleRequest;
import com.pothikar.protikerbackend.util.SessionAuthHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import java.util.*;

/**
 * LibraryController — Public REST API for the Rights Library (অধিকার লাইব্রেরি).
 * All endpoints are public — no authentication required.
 */
@RestController
@RequestMapping("/api/library")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    // ══════════════════════════════════════════
    // 0. GET /api/library/home — Combined home page data (single call)
    // ══════════════════════════════════════════

    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomePageData(
            @RequestParam(defaultValue = "3") int mostReadLimit,
            @RequestParam(defaultValue = "5") int recentLimit
    ) {
        return ResponseEntity.ok(libraryService.getHomePageData(mostReadLimit, recentLimit));
    }

    // ══════════════════════════════════════════
    // 1. GET /api/library/categories
    // ══════════════════════════════════════════

    @GetMapping("/categories")
    public ResponseEntity<List<LegalCategories>> getAllCategories() {
        return ResponseEntity.ok(libraryService.getAllCategories());
    }

    // ══════════════════════════════════════════
    // 2. GET /api/library/categories/{slug}
    // ══════════════════════════════════════════

    @GetMapping("/categories/{slug}")
    public ResponseEntity<LegalCategories> getCategoryBySlug(@PathVariable String slug) {
        return libraryService.getCategoryBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ══════════════════════════════════════════
    // 3. GET /api/library/categories/{categorySlug}/articles
    // ══════════════════════════════════════════

    @GetMapping("/categories/{categorySlug}/articles")
    public ResponseEntity<List<LibraryArticle>> getArticlesByCategory(@PathVariable String categorySlug) {
        return ResponseEntity.ok(libraryService.getArticlesByCategory(categorySlug));
    }

    // ══════════════════════════════════════════
    // 4. GET /api/library/articles/{categorySlug}/{articleSlug}
    //    Increments viewCount on each hit
    // ══════════════════════════════════════════

    @GetMapping("/articles/{categorySlug}/{articleSlug}")
    public ResponseEntity<LibraryArticle> getArticleDetail(
            @PathVariable String categorySlug,
            @PathVariable String articleSlug
    ) {
        return libraryService.getArticleDetail(categorySlug, articleSlug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ══════════════════════════════════════════
    // 5. GET /api/library/articles/most-read?limit=3
    // ══════════════════════════════════════════

    @GetMapping("/articles/most-read")
    public ResponseEntity<List<LibraryArticle>> getMostRead(
            @RequestParam(defaultValue = "3") int limit
    ) {
        return ResponseEntity.ok(libraryService.getMostReadArticles(limit));
    }

    // ══════════════════════════════════════════
    // 6. GET /api/library/articles/recent?limit=5
    // ══════════════════════════════════════════

    @GetMapping("/articles/recent")
    public ResponseEntity<List<LibraryArticle>> getRecent(
            @RequestParam(defaultValue = "5") int limit
    ) {
        return ResponseEntity.ok(libraryService.getRecentArticles(limit));
    }

    // ══════════════════════════════════════════
    // 7. GET /api/library/search?query={q}
    // ══════════════════════════════════════════

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(@RequestParam String query) {
        if (query == null || query.trim().isEmpty()) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("articles", List.of());
            empty.put("categories", List.of());
            return ResponseEntity.ok(empty);
        }
        return ResponseEntity.ok(libraryService.searchLibrary(query.trim()));
    }

    // ══════════════════════════════════════════
    // 8. POST /api/library/articles/{id}/vote
    //    Body: { "helpful": true/false }
    // ══════════════════════════════════════════

    @PostMapping("/articles/{id}/vote")
    public ResponseEntity<Map<String, Integer>> vote(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body
    ) {
        Boolean helpful = body.get("helpful");
        if (helpful == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Map<String, Integer> counts = libraryService.vote(id, helpful);
            return ResponseEntity.ok(counts);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Autowired
    private SessionAuthHelper sessionAuthHelper;

    private Optional<User> requireUser(HttpServletRequest request) {
        return sessionAuthHelper.resolveUser(request);
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "success", false,
                "message", "লগইন প্রয়োজন।"
        ));
    }

    // ══════════════════════════════════════════
    // 9. POST /api/library/articles/submit
    // ══════════════════════════════════════════
    @PostMapping("/articles/submit")
    public ResponseEntity<?> submitArticle(
            @RequestBody SubmitArticleRequest body,
            HttpServletRequest request
    ) {
        Optional<User> userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        User user = userOpt.get();
        try {
            LibraryArticle submitted = libraryService.submitArticle(user, body);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "success", true,
                    "message", "আর্টিকেলটি পর্যালোচনার জন্য জমা দেওয়া হয়েছে।",
                    "data", submitted
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", ex.getMessage()
            ));
        }
    }

    // ══════════════════════════════════════════
    // 10. GET /api/library/articles/my-submissions
    // ══════════════════════════════════════════
    @GetMapping("/articles/my-submissions")
    public ResponseEntity<?> getMySubmissions(HttpServletRequest request) {
        Optional<User> userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", libraryService.getArticlesByAuthor(user)
        ));
    }

    // ══════════════════════════════════════════
    // 11. GET /api/library/articles/pending
    // ══════════════════════════════════════════
    @GetMapping("/articles/pending")
    public ResponseEntity<?> getPendingArticles(HttpServletRequest request) {
        Optional<User> userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        User user = userOpt.get();
        try {
            List<LibraryArticle> pending = libraryService.getPendingArticles(user);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", pending
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", ex.getMessage()
            ));
        }
    }

    // ══════════════════════════════════════════
    // 12. POST /api/library/articles/{id}/review
    // ══════════════════════════════════════════
    @PostMapping("/articles/{id}/review")
    public ResponseEntity<?> reviewArticle(
            @PathVariable Long id,
            @RequestBody ReviewArticleRequest body,
            HttpServletRequest request
    ) {
        Optional<User> userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        User user = userOpt.get();
        try {
            LibraryArticle reviewed = libraryService.reviewArticle(id, body, user);
            String msg = body.isApprove() ? "আর্টিকেলটি সফলভাবে অনুমোদন করা হয়েছে।" : "আর্টিকেলটি বাতিল করা হয়েছে।";
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", msg,
                    "data", reviewed
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", ex.getMessage()
            ));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", ex.getMessage()
            ));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", ex.getMessage()
            ));
        }
    }
}
