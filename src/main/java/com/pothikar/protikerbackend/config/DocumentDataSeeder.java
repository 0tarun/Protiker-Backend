package com.pothikar.protikerbackend.config;

import com.google.gson.Gson;
import com.pothikar.protikerbackend.entity.DocumentTemplate;
import com.pothikar.protikerbackend.entity.LegalCategories;
import com.pothikar.protikerbackend.entity.TemplateField;
import com.pothikar.protikerbackend.enums.FieldType;
import com.pothikar.protikerbackend.repository.DocumentTemplateRepository;
import com.pothikar.protikerbackend.repository.LegalCategoriesRepository;
import com.pothikar.protikerbackend.repository.TemplateFieldRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DocumentDataSeeder {

    private final Gson gson = new Gson();

    @Bean
    CommandLineRunner seedDocumentData(
            LegalCategoriesRepository categoryRepository,
            DocumentTemplateRepository templateRepository,
            TemplateFieldRepository fieldRepository
    ) {
        return args -> {
            if (templateRepository.count() > 0) {
                return;
            }

            Map<String, LegalCategories> categories = seedCategories(categoryRepository);
            seedTemplates(templateRepository, fieldRepository, categories);
        };
    }

    private Map<String, LegalCategories> seedCategories(LegalCategoriesRepository repository) {
        Map<String, LegalCategories> map = new LinkedHashMap<>();
        short order = 1;
        for (String[] row : List.of(
                new String[]{"labour-rights", "শ্রম অধিকার", "Labour Rights"},
                new String[]{"rental", "বাড়িভাড়া", "Rental"},
                new String[]{"domestic-violence", "পারিবারিক সহিংসতা", "Domestic Violence"},
                new String[]{"consumer-rights", "ভোক্তা অধিকার", "Consumer Rights"},
                new String[]{"land-property", "জমি ও সম্পত্তি", "Land & Property"},
                new String[]{"police-arrest", "পুলিশ ও গ্রেফতার", "Police & Arrest"}
        )) {
            String slug = row[0];
            java.util.Optional<LegalCategories> existingOpt = repository.findBySlug(slug);
            if (existingOpt.isPresent()) {
                map.put(row[1], existingOpt.get());
                order++;
            } else {
                LegalCategories category = new LegalCategories();
                category.setSlug(slug);
                category.setNameBn(row[1]);
                category.setNameEn(row[2]);
                category.setDisplayOrder(order++);
                category.setActive(true);
                map.put(row[1], repository.save(category));
            }
        }
        return map;
    }

    private void seedTemplates(
            DocumentTemplateRepository templateRepository,
            TemplateFieldRepository fieldRepository,
            Map<String, LegalCategories> categories
    ) {
        seedTemplate(templateRepository, fieldRepository, categories, unpaidSalaryTemplate());
        seedTemplate(templateRepository, fieldRepository, categories, evictionTemplate());
        seedTemplate(templateRepository, fieldRepository, categories, gdTemplate());
        seedTemplate(templateRepository, fieldRepository, categories, wrongfulTerminationTemplate());
        seedTemplate(templateRepository, fieldRepository, categories, domesticViolenceTemplate());
        seedTemplate(templateRepository, fieldRepository, categories, consumerComplaintTemplate());
    }

    private void seedTemplate(
            DocumentTemplateRepository templateRepository,
            TemplateFieldRepository fieldRepository,
            Map<String, LegalCategories> categories,
            TemplateSeed seed
    ) {
        DocumentTemplate template = new DocumentTemplate();
        template.setCategory(categories.get(seed.categoryBn));
        template.setSlug(seed.slug);
        template.setNameBn(seed.nameBn);
        template.setNameEn(seed.nameEn);
        template.setDescriptionBn(seed.descriptionBn);
        template.setDescriptionEn(seed.descriptionEn);
        template.setAddressedTo(seed.addressedTo);
        template.setLegalBasis(seed.legalBasis);
        template.setSupportsBn(true);
        template.setSupportsEn(true);
        template.setMvp(seed.mvp);
        template.setActive(true);
        template.setDisplayOrder(seed.displayOrder);
        template.setIconBg(seed.iconBg);
        template.setIconColor(seed.iconColor);
        if (seed.submissionGuide != null) {
            template.setSubmissionGuide(gson.toJson(seed.submissionGuide));
        }
        DocumentTemplate saved = templateRepository.save(template);

        short order = 0;
        for (FieldSeed field : seed.fields) {
            TemplateField entity = new TemplateField();
            entity.setTemplate(saved);
            entity.setFieldKey(field.key);
            entity.setLabelBn(field.labelBn);
            entity.setLabelEn(field.labelEn);
            entity.setPlaceholderBn(field.placeholderBn);
            entity.setHintBn(field.hintBn);
            entity.setFieldType(field.type);
            entity.setRequired(field.required);
            entity.setCanPrefillFromChat(field.prefill);
            entity.setStep(field.step);
            entity.setDisplayOrder(order++);
            if (field.options != null) {
                entity.setSelectOptions(gson.toJson(field.options));
            }
            fieldRepository.save(entity);
        }
    }

    private TemplateSeed unpaidSalaryTemplate() {
        return new TemplateSeed(
                "unpaid-salary-notice",
                "বকেয়া বেতন দাবি নোটিশ",
                "Unpaid Salary Demand Notice",
                "শ্রম অধিকার",
                "মালিক / নিয়োগকর্তা",
                "Labour Act 2006 · Sec 132",
                "মালিক বেতন না দিলে এই নোটিশ পাঠান। আইনি ভিত্তিতে আপনার বকেয়া বেতনের দাবি জানান।",
                "Send this notice when salary is unpaid.",
                true, (short) 1, "#E1F5EE", "#1D9E75",
                Map.of(
                        "office_name_bn", "শ্রম পরিদপ্তর বা শ্রম আদালত",
                        "office_name_en", "Labour Directorate / Labour Court",
                        "bring_with_you_bn", "জাতীয় পরিচয়পত্রের কপি, নিয়োগপত্র (থাকলে), বেতন স্লিপ, এই নোটিশের ২ কপি",
                        "instructions_bn", "এই নোটিশ রেজিস্টার্ড ডাকযোগে মালিকের ঠিকানায় পাঠান। ডাক রসিদ সংরক্ষণ করুন। ৭ দিনের মধ্যে সাড়া না পেলে শ্রম আদালতে মামলা দায়ের করতে পারবেন।",
                        "has_fee", false,
                        "deadline_note_bn", "নোটিশ পাঠানোর ৭ দিন পর আইনি পদক্ষেপ নেওয়া যাবে",
                        "free_aid_available", true,
                        "free_aid_contact", "NLASO হেল্পলাইন: 16699"
                ),
                List.of(
                        field("applicant_name", "আবেদনকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম লিখুন", "জাতীয় পরিচয়পত্র অনুযায়ী নাম লিখুন", FieldType.TEXT, true, true, (short) 1),
                        field("applicant_address", "আবেদনকারীর ঠিকানা", "Applicant Address", "আপনার বর্তমান ঠিকানা", "", FieldType.TEXTAREA, true, false, (short) 1),
                        field("applicant_phone", "মোবাইল নম্বর", "Phone", "০১XXXXXXXXX", "১১ ডিজিটের বাংলাদেশি মোবাইল নম্বর", FieldType.PHONE, true, false, (short) 1),
                        field("employer_name", "মালিক / প্রতিষ্ঠানের নাম", "Employer Name", "নিয়োগকর্তা বা প্রতিষ্ঠানের নাম", "", FieldType.TEXT, true, true, (short) 2),
                        field("employer_address", "প্রতিষ্ঠানের ঠিকানা", "Employer Address", "প্রতিষ্ঠানের পূর্ণ ঠিকানা", "", FieldType.TEXTAREA, true, false, (short) 2),
                        field("designation", "আপনার পদবি", "Designation", "আপনার পদ বা পদবি", "", FieldType.TEXT, true, true, (short) 2),
                        field("salary_amount", "মাসিক বেতনের পরিমাণ (৳)", "Monthly Salary", "উদাহরণ: ১৫,০০০", "চুক্তি অনুযায়ী মাসিক বেতন", FieldType.TEXT, true, true, (short) 3),
                        field("unpaid_months", "বকেয়া মাসের সংখ্যা", "Unpaid Months", "", "", FieldType.SELECT, true, true, (short) 3, List.of("১ মাস", "২ মাস", "৩ মাস", "৪ মাস", "৫ মাস", "৬ মাস+")),
                        field("total_due", "মোট বকেয়ার পরিমাণ (৳)", "Total Due", "উদাহরণ: ৪৫,০০০", "মাসিক বেতন × বকেয়া মাস", FieldType.TEXT, true, false, (short) 3),
                        field("notice_date", "নোটিশের তারিখ", "Notice Date", "", "", FieldType.DATE, true, false, (short) 3)
                )
        );
    }

    private TemplateSeed evictionTemplate() {
        return new TemplateSeed(
                "illegal-eviction-complaint",
                "অবৈধ উচ্ছেদ অভিযোগপত্র",
                "Illegal Eviction Complaint",
                "বাড়িভাড়া",
                "নির্বাহী ম্যাজিস্ট্রেট",
                "House Rent Control Act 1991",
                "বাড়িওয়ালা জোরপূর্বক উচ্ছেদ করতে চাইলে এই অভিযোগপত্র দিয়ে আইনি প্রতিকার পান।",
                "Use this complaint for illegal eviction.",
                true, (short) 2, "#E6F1FB", "#378ADD",
                Map.of(
                        "office_name_bn", "নির্বাহী ম্যাজিস্ট্রেট অফিস / জেলা প্রশাসক কার্যালয়",
                        "office_name_en", "Executive Magistrate Office",
                        "bring_with_you_bn", "জাতীয় পরিচয়পত্র, ভাড়ার রসিদ, চুক্তিপত্র (থাকলে), ছবি/ভিডিও প্রমাণ (থাকলে)",
                        "instructions_bn", "অভিযোগপত্রটি ২ কপি প্রিন্ট করে নিকটস্থ নির্বাহী ম্যাজিস্ট্রেট অফিসে জমা দিন। একটি কপিতে গ্রহণ সিল নিয়ে রাখুন।",
                        "has_fee", false,
                        "deadline_note_bn", "উচ্ছেদ ঘটনার পর যত দ্রুত সম্ভব দায়ের করুন",
                        "free_aid_available", true,
                        "free_aid_contact", "BLAST হেল্পলাইন: 01৭১১-৫৫৪৩৯১"
                ),
                List.of(
                        field("applicant_name", "অভিযোগকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("applicant_address", "অভিযোগকারীর ঠিকানা", "Applicant Address", "বর্তমান ঠিকানা", "", FieldType.TEXTAREA, true, false, (short) 1),
                        field("applicant_phone", "মোবাইল নম্বর", "Phone", "০১XXXXXXXXX", "", FieldType.PHONE, true, false, (short) 1),
                        field("landlord_name", "বাড়িওয়ালার নাম", "Landlord Name", "বাড়িওয়ালার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 2),
                        field("property_address", "ভাড়া বাসার ঠিকানা", "Property Address", "ভাড়া বাসার পূর্ণ ঠিকানা", "", FieldType.TEXTAREA, true, false, (short) 2),
                        field("rent_amount", "মাসিক ভাড়ার পরিমাণ (৳)", "Rent Amount", "উদাহরণ: ১০,০০০", "", FieldType.TEXT, true, false, (short) 2),
                        field("eviction_date", "উচ্ছেদের তারিখ / হুমকির তারিখ", "Eviction Date", "", "", FieldType.DATE, true, false, (short) 3),
                        field("eviction_details", "উচ্ছেদের বিবরণ", "Eviction Details", "কিভাবে উচ্ছেদ করা হয়েছে বা হুমকি দেওয়া হয়েছে", "যতটা সম্ভব বিস্তারিত লিখুন", FieldType.TEXTAREA, true, true, (short) 3),
                        field("witnesses", "সাক্ষীর তথ্য (ঐচ্ছিক)", "Witnesses", "সাক্ষীর নাম ও ফোন নম্বর", "", FieldType.TEXTAREA, false, false, (short) 3),
                        field("complaint_date", "অভিযোগের তারিখ", "Complaint Date", "", "", FieldType.DATE, true, false, (short) 3)
                )
        );
    }

    private TemplateSeed gdTemplate() {
        return new TemplateSeed(
                "general-diary-draft",
                "জিডি আবেদন (থানা)",
                "General Diary Draft",
                "পুলিশ ও গ্রেফতার",
                "ভারপ্রাপ্ত কর্মকর্তা, থানা",
                "CrPC 1898",
                "থানায় সাধারণ ডায়েরি (জিডি) করার জন্য আবেদনপত্রের খসড়া তৈরি করুন।",
                "Draft for filing a General Diary at the police station.",
                true, (short) 3, "#FAEEDA", "#EF9F27",
                Map.of(
                        "office_name_bn", "নিকটস্থ থানা (পুলিশ স্টেশন)",
                        "office_name_en", "Nearest Police Station",
                        "bring_with_you_bn", "জাতীয় পরিচয়পত্র, ঘটনা সংশ্লিষ্ট কাগজপত্র বা প্রমাণ, এই আবেদনের প্রিন্ট",
                        "instructions_bn", "থানার ডিউটি অফিসারের কাছে জিডি আবেদন জমা দিন। জিডি নম্বর ও তারিখ লিখে নিন। জিডির কপি সংগ্রহ করুন।",
                        "has_fee", false,
                        "deadline_note_bn", "ঘটনার পর ২৪ ঘণ্টার মধ্যে জিডি করা উত্তম",
                        "free_aid_available", true,
                        "free_aid_contact", "জাতীয় জরুরি সেবা: 999"
                ),
                List.of(
                        field("applicant_name", "আবেদনকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("father_name", "পিতার নাম", "Father Name", "পিতার পূর্ণ নাম", "", FieldType.TEXT, true, false, (short) 1),
                        field("applicant_address", "স্থায়ী ঠিকানা", "Permanent Address", "আপনার স্থায়ী ঠিকানা", "", FieldType.TEXTAREA, true, false, (short) 1),
                        field("applicant_phone", "মোবাইল নম্বর", "Phone", "০১XXXXXXXXX", "", FieldType.PHONE, true, false, (short) 1),
                        field("thana_name", "থানার নাম", "Police Station", "যে থানায় জিডি করবেন", "", FieldType.TEXT, true, false, (short) 2),
                        field("incident_type", "ঘটনার ধরন", "Incident Type", "", "", FieldType.SELECT, true, true, (short) 2, List.of("হারানো / চুরি", "হুমকি / ভয় দেখানো", "মারামারি", "জমি দখল", "অন্যান্য")),
                        field("incident_date", "ঘটনার তারিখ", "Incident Date", "", "", FieldType.DATE, true, false, (short) 2),
                        field("incident_location", "ঘটনার স্থান", "Incident Location", "ঘটনা কোথায় ঘটেছে", "", FieldType.TEXT, true, true, (short) 3),
                        field("incident_details", "ঘটনার বিবরণ", "Incident Details", "ঘটনাটি বিস্তারিত বর্ণনা করুন", "তারিখ, সময়, স্থান, সংশ্লিষ্ট ব্যক্তি সহ বিস্তারিত লিখুন", FieldType.TEXTAREA, true, true, (short) 3),
                        field("gd_date", "জিডির তারিখ", "GD Date", "", "", FieldType.DATE, true, false, (short) 3)
                )
        );
    }

    private TemplateSeed wrongfulTerminationTemplate() {
        return new TemplateSeed(
                "wrongful-termination",
                "অন্যায় ছাঁটাই অভিযোগপত্র",
                "Wrongful Termination Complaint",
                "শ্রম অধিকার",
                "শ্রম আদালত",
                "Labour Act 2006 · Sec 26",
                "বেআইনিভাবে চাকরি থেকে বরখাস্ত হলে শ্রম আদালতে অভিযোগ দায়ের করুন।",
                "Complaint for wrongful termination.",
                false, (short) 4, "#E1F5EE", "#1D9E75",
                null,
                List.of(
                        field("applicant_name", "আবেদনকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("employer_name", "প্রতিষ্ঠানের নাম", "Employer Name", "নিয়োগকর্তার নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("termination_date", "ছাঁটাইয়ের তারিখ", "Termination Date", "", "", FieldType.DATE, true, false, (short) 2),
                        field("termination_details", "ছাঁটাইয়ের বিবরণ", "Termination Details", "কিভাবে ছাঁটাই করা হয়েছে", "", FieldType.TEXTAREA, true, true, (short) 2)
                )
        );
    }

    private TemplateSeed domesticViolenceTemplate() {
        return new TemplateSeed(
                "domestic-violence-complaint",
                "পারিবারিক সহিংসতা অভিযোগপত্র",
                "Domestic Violence Complaint",
                "পারিবারিক সহিংসতা",
                "মহিলা ডেস্ক, পুলিশ",
                "Domestic Violence Act 2010",
                "পারিবারিক সহিংসতার শিকার হলে আইনি সুরক্ষা পেতে এই অভিযোগপত্র ব্যবহার করুন।",
                "Complaint for domestic violence.",
                false, (short) 5, "#FCEBEB", "#E24B4A",
                null,
                List.of(
                        field("applicant_name", "অভিযোগকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("accused_name", "অভিযুক্তের নাম", "Accused Name", "অভিযুক্ত ব্যক্তির নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("incident_details", "ঘটনার বিবরণ", "Incident Details", "ঘটনার বিস্তারিত", "", FieldType.TEXTAREA, true, true, (short) 2)
                )
        );
    }

    private TemplateSeed consumerComplaintTemplate() {
        return new TemplateSeed(
                "consumer-complaint",
                "ভোক্তা অধিকার অভিযোগপত্র",
                "Consumer Rights Complaint",
                "ভোক্তা অধিকার",
                "DNCRP অফিস",
                "Consumer Rights Act 2009",
                "পণ্য বা সেবা নিয়ে প্রতারিত হলে ভোক্তা অধিকার সংরক্ষণ অধিদপ্তরে অভিযোগ করুন।",
                "Complaint for consumer rights violation.",
                false, (short) 6, "#FAEEDA", "#EF9F27",
                null,
                List.of(
                        field("applicant_name", "অভিযোগকারীর নাম", "Applicant Name", "আপনার পূর্ণ নাম", "", FieldType.TEXT, true, true, (short) 1),
                        field("company_name", "প্রতিষ্ঠানের নাম", "Company Name", "যে প্রতিষ্ঠানের বিরুদ্ধে অভিযোগ", "", FieldType.TEXT, true, false, (short) 1),
                        field("complaint_details", "অভিযোগের বিবরণ", "Complaint Details", "ঘটনার বিস্তারিত", "", FieldType.TEXTAREA, true, true, (short) 2)
                )
        );
    }

    private FieldSeed field(
            String key, String labelBn, String labelEn, String placeholderBn, String hintBn,
            FieldType type, boolean required, boolean prefill, short step
    ) {
        return new FieldSeed(key, labelBn, labelEn, placeholderBn, hintBn, type, required, prefill, step, null);
    }

    private FieldSeed field(
            String key, String labelBn, String labelEn, String placeholderBn, String hintBn,
            FieldType type, boolean required, boolean prefill, short step, List<String> options
    ) {
        return new FieldSeed(key, labelBn, labelEn, placeholderBn, hintBn, type, required, prefill, step, options);
    }

    private static class TemplateSeed {
        final String slug;
        final String nameBn;
        final String nameEn;
        final String categoryBn;
        final String addressedTo;
        final String legalBasis;
        final String descriptionBn;
        final String descriptionEn;
        final boolean mvp;
        final short displayOrder;
        final String iconBg;
        final String iconColor;
        final Map<String, Object> submissionGuide;
        final List<FieldSeed> fields;

        TemplateSeed(
                String slug, String nameBn, String nameEn, String categoryBn, String addressedTo,
                String legalBasis, String descriptionBn, String descriptionEn, boolean mvp,
                short displayOrder, String iconBg, String iconColor,
                Map<String, Object> submissionGuide, List<FieldSeed> fields
        ) {
            this.slug = slug;
            this.nameBn = nameBn;
            this.nameEn = nameEn;
            this.categoryBn = categoryBn;
            this.addressedTo = addressedTo;
            this.legalBasis = legalBasis;
            this.descriptionBn = descriptionBn;
            this.descriptionEn = descriptionEn;
            this.mvp = mvp;
            this.displayOrder = displayOrder;
            this.iconBg = iconBg;
            this.iconColor = iconColor;
            this.submissionGuide = submissionGuide;
            this.fields = fields;
        }
    }

    private static class FieldSeed {
        final String key;
        final String labelBn;
        final String labelEn;
        final String placeholderBn;
        final String hintBn;
        final FieldType type;
        final boolean required;
        final boolean prefill;
        final short step;
        final List<String> options;

        FieldSeed(
                String key, String labelBn, String labelEn, String placeholderBn, String hintBn,
                FieldType type, boolean required, boolean prefill, short step, List<String> options
        ) {
            this.key = key;
            this.labelBn = labelBn;
            this.labelEn = labelEn;
            this.placeholderBn = placeholderBn;
            this.hintBn = hintBn;
            this.type = type;
            this.required = required;
            this.prefill = prefill;
            this.step = step;
            this.options = options;
        }
    }
}
