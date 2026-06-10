package com.pothikar.protikerbackend.config;

import com.google.gson.Gson;
import com.pothikar.protikerbackend.entity.LegalCategories;
import com.pothikar.protikerbackend.entity.LibraryArticle;
import com.pothikar.protikerbackend.repository.LegalCategoriesRepository;
import com.pothikar.protikerbackend.repository.LibraryArticleRepository;
import com.pothikar.protikerbackend.service.LibraryRAGService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.time.LocalDate;
import java.util.*;

/**
 * LibraryDataSeeder — Seeds 10 categories (with library fields),
 * 3 full articles, and 20 stub articles on startup.
 * Also triggers RAG indexing for full articles.
 */
@Configuration
public class LibraryDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(LibraryDataSeeder.class);
    private final Gson gson = new Gson();

    @Bean
    @Order(2)
    CommandLineRunner seedLibraryData(
            LegalCategoriesRepository categoryRepo,
            LibraryArticleRepository articleRepo,
            LibraryRAGService ragService
    ) {
        return args -> {
            // Deactivate duplicate/legacy categories
            categoryRepo.findBySlug("labour-rights").ifPresent(cat -> {
                cat.setActive(false);
                categoryRepo.save(cat);
                log.info("Deactivated legacy category: labour-rights");
            });
            categoryRepo.findBySlug("rental").ifPresent(cat -> {
                cat.setActive(false);
                categoryRepo.save(cat);
                log.info("Deactivated legacy category: rental");
            });

            // Approve any legacy articles with empty or null status
            int approvedCount = articleRepo.approveLegacyArticles();
            if (approvedCount > 0) {
                log.info("✅ Fixed and approved {} legacy articles with empty/null status.", approvedCount);
            }

            // Skip if articles already exist
            if (articleRepo.count() > 0) {
                log.info("📚 Library data already seeded. Skipping.");
                return;
            }

            log.info("📚 Seeding Rights Library data...");

            // 1. Upsert categories with library-specific fields
            seedCategoryFields(categoryRepo);

            // 2. Seed 3 full articles
            List<LibraryArticle> fullArticles = new ArrayList<>();
            fullArticles.add(seedFullArticle1(articleRepo));
            fullArticles.add(seedFullArticle2(articleRepo));
            fullArticles.add(seedFullArticle3(articleRepo));

            // 3. Seed 20 stub articles
            seedStubArticles(articleRepo);

            // 4. Index full articles into RAG pipeline
            for (LibraryArticle article : fullArticles) {
                try {
                    ragService.indexArticle(article);
                } catch (Exception e) {
                    log.warn("⚠️ RAG indexing failed for '{}': {}. App continues.", article.getSlug(), e.getMessage());
                }
            }

            log.info("🎉 Library seeding complete! 3 full articles + 20 stubs created.");
        };
    }

    // ══════════════════════════════════════════════════════════
    // Category library fields update
    // ══════════════════════════════════════════════════════════

    private void seedCategoryFields(LegalCategoriesRepository repo) {
        updateOrCreateCategory(repo, "labour", "শ্রম অধিকার", "Labour Rights", "Briefcase",
                "#1D9E75", "#E1F5EE", "#0F6E56",
                "বাংলাদেশ শ্রম আইন ২০০৬", "শ্রমিক ও কর্মজীবীদের আইনি অধিকার",
                "বেতন,ছুটি,বরখাস্ত,নিরাপত্তা", 8, (short) 1);

        updateOrCreateCategory(repo, "house-rent", "বাড়িভাড়া", "House Rent", "Home",
                "#378ADD", "#E6F1FB", "#185FA5",
                "বাড়িভাড়া নিয়ন্ত্রণ আইন ১৯৯১", "ভাড়াটিয়া ও বাড়িওয়ালার অধিকার",
                "চুক্তি,উচ্ছেদ,মেরামত,ভাড়া বৃদ্ধি", 6, (short) 2);

        updateOrCreateCategory(repo, "domestic-violence", "পারিবারিক সহিংসতা", "Domestic Violence", "Heart",
                "#E24B4A", "#FCEBEB", "#A32D2D",
                "পারিবারিক সহিংসতা আইন ২০১০", "পারিবারিক সহিংসতা থেকে সুরক্ষা",
                "শারীরিক,মানসিক,আইনি সহায়তা,আশ্রয়", 7, (short) 3);

        updateOrCreateCategory(repo, "consumer-rights", "ভোক্তা অধিকার", "Consumer Rights", "ShoppingCart",
                "#EF9F27", "#FAEEDA", "#854F0B",
                "ভোক্তা অধিকার সংরক্ষণ আইন ২০০৯", "পণ্য ও সেবায় প্রতারণার প্রতিকার",
                "পণ্য,সেবা,ডিজিটাল,রসিদ", 5, (short) 4);

        updateOrCreateCategory(repo, "land-property", "জমি ও সম্পত্তি", "Land & Property", "Mountain",
                "#639922", "#EAF3DE", "#3B6D11",
                "রেজিস্ট্রেশন আইন ১৯০৮", "জমি, খতিয়ান ও সম্পত্তির অধিকার",
                "খতিয়ান,রেজিস্ট্রেশন,উত্তরাধিকার,বিরোধ", 7, (short) 5);

        updateOrCreateCategory(repo, "police-arrest", "পুলিশ ও গ্রেফতার", "Police & Arrest", "Shield",
                "#7C3AED", "#F3E8FF", "#5B21B6",
                "ফৌজদারি কার্যবিধি ১৮৯৮", "গ্রেফতার ও পুলিশ হয়রানিতে অধিকার",
                "গ্রেফতার,জামিন,জিডি,রিমান্ড", 6, (short) 6);

        updateOrCreateCategory(repo, "women-rights", "নারী অধিকার", "Women Rights", "Users",
                "#EC4899", "#FCE7F3", "#9D174D",
                "নারী ও শিশু নির্যাতন দমন আইন ২০০০", "নারীর আইনি সুরক্ষা ও সমান অধিকার",
                "তালাক,ভরণপোষণ,হয়রানি,উত্তরাধিকার", 8, (short) 7);

        updateOrCreateCategory(repo, "children-rights", "শিশু অধিকার", "Children Rights", "Baby",
                "#06B6D4", "#ECFDFD", "#0E7490",
                "শিশু আইন ২০১৩", "শিশুর সুরক্ষা ও মৌলিক অধিকার",
                "শিক্ষা,শ্রম,হেফাজত,যত্ন", 5, (short) 8);

        updateOrCreateCategory(repo, "civic-voting", "নাগরিক ও ভোটাধিকার", "Civic & Voting Rights", "Vote",
                "#8B5CF6", "#F3E8FF", "#6D28D9",
                "গণপ্রতিনিধিত্ব আদেশ ১৯৭২", "ভোট ও নাগরিক অধিকার",
                "ভোটার,নিবন্ধন,অভিযোগ,সংসদ", 4, (short) 9);

        updateOrCreateCategory(repo, "disability-rights", "প্রতিবন্ধী অধিকার", "Disability Rights", "Accessibility",
                "#14B8A6", "#CCFBF1", "#0F766E",
                "প্রতিবন্ধী ব্যক্তির অধিকার ও সুরক্ষা আইন ২০১৩", "প্রতিবন্ধী ব্যক্তিদের অধিকার",
                "শিক্ষা,কর্মসংস্থান,সুবিধা,সহায়তা", 4, (short) 10);
    }

    private void updateOrCreateCategory(
            LegalCategoriesRepository repo, String slug, String nameBn, String nameEn,
            String iconKey, String color, String lightColor, String darkColor,
            String lawBn, String descriptionBn, String subTags, int articleCount, short order
    ) {
        Optional<LegalCategories> opt = repo.findBySlug(slug);
        LegalCategories cat;
        if (opt.isPresent()) {
            cat = opt.get();
        } else {
            cat = new LegalCategories();
            cat.setSlug(slug);
            cat.setNameBn(nameBn);
            cat.setNameEn(nameEn);
            cat.setActive(true);
        }
        cat.setIconKey(iconKey);
        cat.setDisplayOrder(order);
        cat.setColor(color);
        cat.setLightColor(lightColor);
        cat.setDarkColor(darkColor);
        cat.setLawBn(lawBn);
        cat.setDescriptionBn(descriptionBn);
        cat.setSubTags(subTags);
        cat.setArticleCount(articleCount);
        repo.save(cat);
    }

    // ══════════════════════════════════════════════════════════
    // Full Article 1 — Labour: বেতন না পেলে কী করবেন?
    // ══════════════════════════════════════════════════════════

    private LibraryArticle seedFullArticle1(LibraryArticleRepository repo) {
        LibraryArticle a = new LibraryArticle();
        a.setCategorySlug("labour");
        a.setSlug("unpaid-salary");
        a.setTitleBn("বেতন না পেলে কী করবেন?");
        a.setDifficulty("easy");
        a.setReadTimeMins(5);
        a.setViewCount(2345);
        a.setAvgRating(4.6);
        a.setHelpfulCount(218);
        a.setNotHelpfulCount(12);
        a.setPublishedAt(LocalDate.of(2026, 5, 10));
        a.setTags("বেতন,শ্রমিক");
        a.setLawsCited(gson.toJson(List.of(
                Map.of("name", "বাংলাদেশ শ্রম আইন", "section", "ধারা ১২৩"),
                Map.of("name", "বাংলাদেশ শ্রম আইন", "section", "ধারা ১৩২")
        )));
        a.setRelatedSlugs("wrongful-termination,overtime-rights");
        a.setSections(gson.toJson(List.of(
                Map.of("id", "intro", "heading", "সহজ ভূমিকা",
                        "content", "আপনি যদি কর্মজীবী হন এবং মালিক আপনার বেতন না দেন, তাহলে বাংলাদেশের আইন আপনাকে সুরক্ষা দেয়। অনেক শ্রমিক জানেন না যে এই পরিস্থিতিতে সরকারি সহায়তা পাওয়া সম্ভব। এই প্রবন্ধে আপনি জানতে পারবেন কীভাবে আপনার প্রাপ্য বেতন আদায় করা যায়।"),
                Map.of("id", "rights", "heading", "আপনার অধিকার কী?",
                        "content", "বাংলাদেশ শ্রম আইন ২০০৬ এর ধারা ১২৩ অনুযায়ী, প্রতিটি শ্রমিক নির্ধারিত সময়ে বেতন পাওয়ার অধিকারী। মাস শেষ হওয়ার ৭ কার্যদিবসের মধ্যে বেতন প্রদান না করা আইন অনুযায়ী শাস্তিযোগ্য অপরাধ। আপনি চাকরি ছেড়ে দিলেও বকেয়া বেতন আদায় করার অধিকার আপনার আছে।",
                        "law_tags", List.of(Map.of("name", "বাংলাদেশ শ্রম আইন", "section", "ধারা ১২৩"))),
                Map.of("id", "conditions", "heading", "কী কী শর্তে এই অধিকার পাবেন?",
                        "checklist", List.of(
                                "আপনি কর্মরত বা সাম্প্রতিক চাকরি ছেড়েছেন",
                                "মালিক নির্ধারিত সময়ে বেতন দেননি",
                                "আপনার কাছে বেতন স্লিপ বা প্রমাণ থাকলে ভালো",
                                "নিয়োগপত্র না থাকলেও দাবি করা যাবে")),
                Map.of("id", "steps", "heading", "এখনই যা করবেন",
                        "steps", List.of(
                                "সমস্ত বেতন স্লিপ, চুক্তিপত্র ও প্রমাণ সংগ্রহ করুন।",
                                "মালিককে লিখিত নোটিশ পাঠান। (Document Automator ব্যবহার করুন।)",
                                "৭ দিনের মধ্যে সাড়া না পেলে স্থানীয় শ্রম অফিসে অভিযোগ করুন।",
                                "প্রয়োজনে শ্রম আদালতে মামলা দায়ের করুন।")),
                Map.of("id", "where", "heading", "কোথায় যাবেন?",
                        "offices", List.of(
                                Map.of("name", "জেলা শ্রম অফিস", "address", "আপনার জেলার শ্রম ভবন", "note", "অভিযোগ দায়ের করুন"),
                                Map.of("name", "শ্রম আদালত", "address", "ঢাকা — পুরানা পল্টন", "note", "মামলা দায়ের করুন"))),
                Map.of("id", "free_aid", "heading", "বিনামূল্যে সহায়তা",
                        "aids", List.of(
                                Map.of("name", "NLASO হেল্পলাইন", "contact", "16699", "type", "phone"),
                                Map.of("name", "BLAST", "contact", "+880-2-9346145", "type", "phone"),
                                Map.of("name", "জাতীয় মহিলা আইনজীবী সমিতি", "contact", "01712-345678", "type", "phone"))),
                Map.of("id", "warning", "heading", "যা করবেন না",
                        "content", "দালালকে কোনো টাকা দেবেন না। অনেকে প্রতারণার শিকার হন। NLASO বা শ্রম অফিসের সেবা সম্পূর্ণ বিনামূল্যে। মালিকের সাথে মৌখিক সমঝোতায় সন্তুষ্ট না হয়ে লিখিত প্রমাণ নিন।"),
                Map.of("id", "deadline", "heading", "সময়সীমা",
                        "content", "ঘটনার তারিখ থেকে সর্বোচ্চ ১২ মাসের মধ্যে শ্রম আদালতে মামলা দায়ের করতে হবে। দেরি হলে দাবি বাতিল হতে পারে।")
        )));
        return repo.save(a);
    }

    // ══════════════════════════════════════════════════════════
    // Full Article 2 — House Rent: বাড়িওয়ালা উচ্ছেদ করতে পারবেন কখন?
    // ══════════════════════════════════════════════════════════

    private LibraryArticle seedFullArticle2(LibraryArticleRepository repo) {
        LibraryArticle a = new LibraryArticle();
        a.setCategorySlug("house-rent");
        a.setSlug("illegal-eviction");
        a.setTitleBn("বাড়িওয়ালা উচ্ছেদ করতে পারবেন কখন?");
        a.setDifficulty("easy");
        a.setReadTimeMins(6);
        a.setViewCount(2118);
        a.setAvgRating(4.4);
        a.setHelpfulCount(156);
        a.setNotHelpfulCount(9);
        a.setPublishedAt(LocalDate.of(2026, 5, 8));
        a.setTags("উচ্ছেদ,বাড়িভাড়া");
        a.setLawsCited(gson.toJson(List.of(
                Map.of("name", "বাড়িভাড়া নিয়ন্ত্রণ আইন", "section", "ধারা ১৮")
        )));
        a.setRelatedSlugs("rent-increase-rules,repair-rights");
        a.setSections(gson.toJson(List.of(
                Map.of("id", "intro", "heading", "সহজ ভূমিকা",
                        "content", "অনেক ভাড়াটিয়া জানেন না যে বাড়িওয়ালা ইচ্ছেমতো উচ্ছেদ করতে পারেন না। বাংলাদেশের আইনে ভাড়াটিয়ার সুরক্ষার জন্য কঠোর বিধি আছে।"),
                Map.of("id", "rights", "heading", "আপনার অধিকার কী?",
                        "content", "বাড়িভাড়া নিয়ন্ত্রণ আইন ১৯৯১ অনুযায়ী বাড়িওয়ালা আদালতের আদেশ ছাড়া আপনাকে বের করতে পারবেন না। জোরপূর্বক উচ্ছেদ একটি শাস্তিযোগ্য অপরাধ।",
                        "law_tags", List.of(Map.of("name", "বাড়িভাড়া নিয়ন্ত্রণ আইন", "section", "ধারা ১৮"))),
                Map.of("id", "conditions", "heading", "কী কী শর্তে এই অধিকার পাবেন?",
                        "checklist", List.of(
                                "আপনি নিয়মিত ভাড়া পরিশোধ করেছেন",
                                "ভাড়ার চুক্তি বৈধভাবে চলছে",
                                "বাড়িওয়ালা আইনি নোটিশ ছাড়াই বের করতে চাইছেন")),
                Map.of("id", "steps", "heading", "এখনই যা করবেন",
                        "steps", List.of(
                                "ভাড়া পরিশোধের রসিদ ও চুক্তিপত্র সংগ্রহ করুন।",
                                "নির্বাহী ম্যাজিস্ট্রেট অফিসে অভিযোগ করুন।",
                                "প্রয়োজনে BLAST বা NLASO-র সহায়তা নিন।",
                                "আদালতে উচ্ছেদ স্থগিতাদেশের আবেদন করুন।")),
                Map.of("id", "where", "heading", "কোথায় যাবেন?",
                        "offices", List.of(
                                Map.of("name", "নির্বাহী ম্যাজিস্ট্রেট অফিস", "address", "আপনার জেলা সদর", "note", "জরুরি অভিযোগ"),
                                Map.of("name", "হাউস রেন্ট কন্ট্রোলার", "address", "জেলা প্রশাসক ভবন", "note", "আনুষ্ঠানিক অভিযোগ"))),
                Map.of("id", "free_aid", "heading", "বিনামূল্যে সহায়তা",
                        "aids", List.of(
                                Map.of("name", "NLASO", "contact", "16699", "type", "phone"),
                                Map.of("name", "BLAST", "contact", "+880-2-9346145", "type", "phone"))),
                Map.of("id", "warning", "heading", "যা করবেন না",
                        "content", "ভয় পেয়ে চলে যাবেন না। বাড়িওয়ালাকে বিদ্যুৎ বা পানি বন্ধ করতে দেবেন না। মৌখিক হুমকিতে ভয় না পেয়ে থানায় জিডি করুন।"),
                Map.of("id", "deadline", "heading", "সময়সীমা",
                        "content", "উচ্ছেদের হুমকি পাওয়ার সাথে সাথেই আইনি পদক্ষেপ নিন। দেরি করলে সমস্যা আরো জটিল হতে পারে।")
        )));
        return repo.save(a);
    }

    // ══════════════════════════════════════════════════════════
    // Full Article 3 — Police: পুলিশ গ্রেফতার করলে আমার অধিকার?
    // ══════════════════════════════════════════════════════════

    private LibraryArticle seedFullArticle3(LibraryArticleRepository repo) {
        LibraryArticle a = new LibraryArticle();
        a.setCategorySlug("police-arrest");
        a.setSlug("arrest-rights");
        a.setTitleBn("পুলিশ গ্রেফতার করলে আমার অধিকার?");
        a.setDifficulty("easy");
        a.setReadTimeMins(7);
        a.setViewCount(1956);
        a.setAvgRating(4.7);
        a.setHelpfulCount(203);
        a.setNotHelpfulCount(8);
        a.setPublishedAt(LocalDate.of(2026, 5, 12));
        a.setTags("গ্রেফতার,পুলিশ,জামিন");
        a.setLawsCited(gson.toJson(List.of(
                Map.of("name", "সংবিধান", "section", "অনুচ্ছেদ ৩৩"),
                Map.of("name", "ফৌজদারি কার্যবিধি", "section", "ধারা ৬১"),
                Map.of("name", "ফৌজদারি কার্যবিধি", "section", "ধারা ১৬৭")
        )));
        a.setRelatedSlugs("bail-process,gd-filing");
        a.setSections(gson.toJson(List.of(
                Map.of("id", "intro", "heading", "সহজ ভূমিকা",
                        "content", "পুলিশ গ্রেফতার করলে অনেকেই ভয়ে কিছু বলতে পারেন না। কিন্তু আপনার কিছু মৌলিক অধিকার আছে যা পুলিশও লঙ্ঘন করতে পারবে না।"),
                Map.of("id", "rights", "heading", "আপনার অধিকার কী?",
                        "content", "গ্রেফতারের পর আপনার ৫টি মূল অধিকার আছে। সংবিধানের অনুচ্ছেদ ৩৩ এবং ফৌজদারি কার্যবিধি অনুযায়ী আপনি এই অধিকারগুলো পাবেন।",
                        "law_tags", List.of(Map.of("name", "সংবিধান", "section", "অনুচ্ছেদ ৩৩"))),
                Map.of("id", "conditions", "heading", "গ্রেফতারের পর আপনার ৫টি অধিকার",
                        "checklist", List.of(
                                "গ্রেফতারের কারণ জানার অধিকার",
                                "আইনজীবীর সাথে কথা বলার অধিকার",
                                "পরিবারকে জানানোর অধিকার",
                                "২৪ ঘণ্টার মধ্যে ম্যাজিস্ট্রেটের সামনে হাজির হওয়ার অধিকার",
                                "নির্যাতন থেকে সুরক্ষার অধিকার")),
                Map.of("id", "steps", "heading", "এখনই যা করবেন",
                        "steps", List.of(
                                "শান্ত থাকুন এবং প্রতিরোধ করবেন না।",
                                "গ্রেফতারের কারণ জিজ্ঞেস করুন।",
                                "আইনজীবী বা পরিবারকে জানানোর অনুরোধ করুন।",
                                "থানার নাম ও অফিসারের পরিচয় মনে রাখুন।",
                                "কোনো কাগজে স্বাক্ষর করার আগে আইনজীবী দেখান।")),
                Map.of("id", "where", "heading", "কোথায় সাহায্য পাবেন?",
                        "offices", List.of(
                                Map.of("name", "NLASO", "address", "16699", "note", "বিনামূল্যে আইনি সহায়তা"),
                                Map.of("name", "মানবাধিকার কমিশন", "address", "ঢাকা", "note", "নির্যাতনের অভিযোগ"))),
                Map.of("id", "free_aid", "heading", "বিনামূল্যে সহায়তা",
                        "aids", List.of(
                                Map.of("name", "NLASO", "contact", "16699", "type", "phone"),
                                Map.of("name", "জাতীয় মানবাধিকার কমিশন", "contact", "16108", "type", "phone"))),
                Map.of("id", "warning", "heading", "যা করবেন না",
                        "content", "পুলিশের সাথে ঝগড়া করবেন না। মিথ্যা স্বীকারোক্তিতে সই করবেন না। অতিরিক্ত টাকা দিয়ে ছাড়ানোর চেষ্টা করবেন না — এটি দুর্নীতিতে সহায়তা।"),
                Map.of("id", "deadline", "heading", "গুরুত্বপূর্ণ সময়সীমা",
                        "content", "গ্রেফতারের ২৪ ঘণ্টার মধ্যে ম্যাজিস্ট্রেটের সামনে না নিলে হাইকোর্টে হেবিয়াস কর্পাস পিটিশন করা যাবে।")
        )));
        return repo.save(a);
    }

    // ══════════════════════════════════════════════════════════
    // 20 Stub Articles (2 per remaining category + extras)
    // ══════════════════════════════════════════════════════════

    private void seedStubArticles(LibraryArticleRepository repo) {
        // Labour stubs
        stub(repo, "labour", "wrongful-termination", "অবৈধভাবে চাকরি থেকে বরখাস্ত হলে কী করবেন?", "medium", 6, 1234, "2026-05-15", "বরখাস্ত,শ্রমিক");
        stub(repo, "labour", "overtime-rights", "ওভারটাইমের টাকা পাওয়ার অধিকার", "easy", 4, 987, "2026-05-18", "ওভারটাইম,বেতন");

        // House rent stubs
        stub(repo, "house-rent", "rent-increase-rules", "বাড়িওয়ালা কতটুকু ভাড়া বাড়াতে পারবেন?", "easy", 4, 1567, "2026-05-06", "ভাড়া বৃদ্ধি,চুক্তি");
        stub(repo, "house-rent", "repair-rights", "বাড়ি মেরামতের দায়িত্ব কার?", "easy", 3, 876, "2026-05-04", "মেরামত,দায়িত্ব");

        // Domestic violence stubs
        stub(repo, "domestic-violence", "restraining-order", "সুরক্ষা আদেশ কীভাবে পাবেন?", "medium", 5, 1102, "2026-05-20", "সুরক্ষা,আশ্রয়");
        stub(repo, "domestic-violence", "safe-shelter", "সরকারি আশ্রয়কেন্দ্র কোথায় পাবেন?", "easy", 3, 893, "2026-05-22", "আশ্রয়,সহায়তা");

        // Consumer rights stubs
        stub(repo, "consumer-rights", "fake-product", "নকল পণ্য বিক্রেতার বিরুদ্ধে অভিযোগ করুন", "easy", 4, 1234, "2026-05-14", "পণ্য,প্রতারণা");
        stub(repo, "consumer-rights", "digital-fraud", "অনলাইনে প্রতারণার শিকার হলে কী করবেন?", "medium", 5, 1789, "2026-05-16", "ডিজিটাল,প্রতারণা");

        // Land stubs
        stub(repo, "land-property", "khatian-check", "খতিয়ান ও মৌজা কীভাবে যাচাই করবেন?", "medium", 6, 2100, "2026-05-02", "খতিয়ান,যাচাই");
        stub(repo, "land-property", "land-inheritance", "উত্তরাধিকার সূত্রে জমি পাওয়ার নিয়ম", "advanced", 8, 1654, "2026-05-01", "উত্তরাধিকার,জমি");

        // Police stubs
        stub(repo, "police-arrest", "bail-process", "জামিন পাওয়ার প্রক্রিয়া ও নিয়ম", "medium", 6, 1432, "2026-05-09", "জামিন,আদালত");
        stub(repo, "police-arrest", "gd-filing", "সাধারণ ডায়েরি (জিডি) কীভাবে করবেন?", "easy", 3, 2234, "2026-05-11", "জিডি,থানা");

        // Women rights stubs
        stub(repo, "women-rights", "divorce-rights", "তালাকের পর স্ত্রীর আইনি অধিকার", "medium", 7, 1876, "2026-05-17", "তালাক,অধিকার");
        stub(repo, "women-rights", "workplace-harassment", "কর্মক্ষেত্রে যৌন হয়রানিতে কী করবেন?", "medium", 5, 1543, "2026-05-19", "হয়রানি,কর্মক্ষেত্র");

        // Children rights stubs
        stub(repo, "children-rights", "child-labour-law", "শিশুশ্রম আইন ও কোথায় অভিযোগ করবেন", "easy", 4, 987, "2026-05-21", "শিশুশ্রম,সুরক্ষা");
        stub(repo, "children-rights", "child-custody", "বিবাহবিচ্ছেদের পর শিশুর হেফাজত", "medium", 5, 1123, "2026-05-23", "হেফাজত,শিশু");

        // Civic voting stubs
        stub(repo, "civic-voting", "voter-registration", "ভোটার তালিকায় নাম নিবন্ধন করবেন কীভাবে?", "easy", 4, 1345, "2026-05-03", "ভোটার,নিবন্ধন");
        stub(repo, "civic-voting", "election-complaint", "নির্বাচনী অনিয়মের বিরুদ্ধে অভিযোগ", "medium", 5, 876, "2026-05-05", "নির্বাচন,অভিযোগ");

        // Disability rights stubs
        stub(repo, "disability-rights", "disability-quota", "প্রতিবন্ধীদের চাকরির কোটা ও সুবিধা", "easy", 4, 765, "2026-05-07", "কোটা,কর্মসংস্থান");
        stub(repo, "disability-rights", "disability-card", "প্রতিবন্ধী সনদ কীভাবে পাবেন?", "easy", 3, 654, "2026-05-13", "সনদ,নিবন্ধন");
    }

    private void stub(
            LibraryArticleRepository repo, String catSlug, String slug,
            String titleBn, String difficulty, int readTime, int views,
            String published, String tags
    ) {
        LibraryArticle a = new LibraryArticle();
        a.setCategorySlug(catSlug);
        a.setSlug(slug);
        a.setTitleBn(titleBn);
        a.setDifficulty(difficulty);
        a.setReadTimeMins(readTime);
        a.setViewCount(views);
        a.setPublishedAt(LocalDate.parse(published));
        a.setTags(tags);
        a.setSections(null); // stub = no sections
        repo.save(a);
    }
}
