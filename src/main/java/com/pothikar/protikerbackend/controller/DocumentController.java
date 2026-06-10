package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.dto.document.CreateDocumentRequest;
import com.pothikar.protikerbackend.dto.document.DocumentDetailDto;
import com.pothikar.protikerbackend.entity.User;
import com.pothikar.protikerbackend.service.DocumentService;
import com.pothikar.protikerbackend.util.SessionAuthHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private SessionAuthHelper sessionAuthHelper;

    @GetMapping("/categories")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", documentService.getCategories()
        ));
    }

    @GetMapping("/templates")
    public ResponseEntity<?> getTemplates(@RequestParam(required = false) String category) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", documentService.getTemplates(category)
        ));
    }

    @GetMapping("/templates/{slug}")
    public ResponseEntity<?> getTemplate(@PathVariable String slug) {
        return documentService.getTemplateBySlug(slug)
                .map(dto -> ResponseEntity.ok(Map.of("success", true, "data", dto)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "success", false,
                        "message", "টেমপ্লেট পাওয়া যায়নি।"
                )));
    }

    @GetMapping
    public ResponseEntity<?> listDocuments(
            HttpServletRequest request,
            @RequestParam(required = false) String status
    ) {
        return requireUser(request)
                .map(user -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("success", true);
                    body.put("data", documentService.getUserDocuments(user, status));
                    body.put("stats", documentService.getUserDocumentStats(user));
                    return ResponseEntity.ok(body);
                })
                .orElse(unauthorized());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDocument(@PathVariable Long id, HttpServletRequest request) {
        var userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        return documentService.getDocumentDetail(userOpt.get(), id)
                .map(dto -> ResponseEntity.ok(Map.of("success", true, "data", dto)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "success", false,
                        "message", "দলিল পাওয়া যায়নি।"
                )));
    }

    @PostMapping
    public ResponseEntity<?> createDocument(
            @RequestBody CreateDocumentRequest body,
            HttpServletRequest request
    ) {
        return requireUser(request)
                .map(user -> {
                    try {
                        DocumentDetailDto created = documentService.createDocument(user, body);
                        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                                "success", true,
                                "data", created
                        ));
                    } catch (IllegalArgumentException ex) {
                        return ResponseEntity.badRequest().body(Map.of(
                                "success", false,
                                "message", ex.getMessage()
                        ));
                    }
                })
                .orElse(unauthorized());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDocument(
            @PathVariable Long id,
            @RequestBody CreateDocumentRequest body,
            HttpServletRequest request
    ) {
        return requireUser(request)
                .map(user -> {
                    try {
                        DocumentDetailDto updated = documentService.updateDocument(user, id, body);
                        return ResponseEntity.ok(Map.of(
                                "success", true,
                                "data", updated
                        ));
                    } catch (IllegalArgumentException ex) {
                        return ResponseEntity.badRequest().body(Map.of(
                                "success", false,
                                "message", ex.getMessage()
                        ));
                    }
                })
                .orElse(unauthorized());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            HttpServletRequest request
    ) {
        var userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        return documentService.updateDocumentStatus(userOpt.get(), id, status)
                .map(dto -> ResponseEntity.ok(Map.of("success", true, "data", dto)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "success", false,
                        "message", "দলিল পাওয়া যায়নি।"
                )));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocument(@PathVariable Long id, HttpServletRequest request) {
        var userOpt = requireUser(request);
        if (userOpt.isEmpty()) {
            return unauthorized();
        }
        try {
            boolean deleted = documentService.deleteDocument(userOpt.get(), id);
            if (deleted) {
                return ResponseEntity.ok(Map.of("success", true, "message", "দলিলটি সফলভাবে মুছে ফেলা হয়েছে।"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "success", false,
                        "message", "দলিল পাওয়া যায়নি।"
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "সার্ভার এরর: " + e.getMessage(),
                    "error", e.getClass().getName()
            ));
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadDocument(@PathVariable Long id, HttpServletRequest request) {
        return requireUser(request)
                .map(user -> {
                    try {
                        byte[] pdf = documentService.downloadDocumentPdf(user, id);
                        return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                        "attachment; filename=\"protiker-document-" + id + ".pdf\"")
                                .contentType(MediaType.APPLICATION_PDF)
                                .body(pdf);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        return ResponseEntity.badRequest().body(Map.of(
                                "success", false,
                                "message", ex.getMessage()
                        ));
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                                "success", false,
                                "message", "PDF তৈরি করতে সমস্যা হয়েছে।"
                        ));
                    }
                })
                .orElse(unauthorized());
    }

    private java.util.Optional<User> requireUser(HttpServletRequest request) {
        return sessionAuthHelper.resolveUser(request);
    }

    private ResponseEntity<Map<String, Object>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "success", false,
                "message", "লগইন প্রয়োজন।"
        ));
    }
}
