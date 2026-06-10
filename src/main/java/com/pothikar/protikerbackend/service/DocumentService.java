package com.pothikar.protikerbackend.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.pothikar.protikerbackend.dto.document.*;
import com.pothikar.protikerbackend.entity.*;
import com.pothikar.protikerbackend.enums.DocStatus;
import com.pothikar.protikerbackend.enums.GenerationMethod;
import com.pothikar.protikerbackend.enums.Language;
import com.pothikar.protikerbackend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Type;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final Type GUIDE_TYPE = new TypeToken<Map<String, Object>>() {}.getType();
    private static final Type OPTIONS_TYPE = new TypeToken<List<String>>() {}.getType();

    @Autowired
    private DocumentTemplateRepository templateRepository;

    @Autowired
    private TemplateFieldRepository fieldRepository;

    @Autowired
    private GeneratedDocumentsRepository documentsRepository;

    @Autowired
    private LegalCategoriesRepository categoriesRepository;

    @Autowired
    private ChatSessionsRepository chatSessionsRepository;

    @Autowired
    private DocumentPdfService pdfService;

    private final Gson gson = new Gson();

    public List<CategoryDto> getCategories() {
        return categoriesRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(cat -> new CategoryDto(cat.getId(), cat.getSlug(), cat.getNameBn(), cat.getNameEn(), cat.getIconKey()))
                .collect(Collectors.toList());
    }

    public List<TemplateSummaryDto> getTemplates(String category) {
        List<DocumentTemplate> templates;
        if (category == null || category.isBlank() || "সব ধরন".equals(category)) {
            templates = templateRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        } else {
            templates = templateRepository.findByIsActiveTrueAndCategory_NameBnOrderByDisplayOrderAsc(category);
        }
        return templates.stream().map(this::toTemplateSummary).collect(Collectors.toList());
    }

    public Optional<TemplateDetailDto> getTemplateBySlug(String slug) {
        return templateRepository.findBySlug(slug).map(template -> {
            TemplateDetailDto dto = new TemplateDetailDto();
            copyTemplateSummary(template, dto);
            dto.setFields(getTemplateFields(template.getId()));
            dto.setSubmissionGuide(parseGuide(template.getSubmissionGuide()));
            return dto;
        });
    }

    public List<DocumentSummaryDto> getUserDocuments(User user, String statusFilter) {
        return documentsRepository.findByUser_IdOrderByCreatedAtDesc(user.getId()).stream()
                .filter(doc -> matchesStatus(doc, statusFilter))
                .map(this::toDocumentSummary)
                .collect(Collectors.toList());
    }

    public DocumentStatsDto getUserDocumentStats(User user) {
        long total = documentsRepository.countByUser_Id(user.getId());
        long downloaded = documentsRepository.countByUser_IdAndDocStatus(user.getId(), DocStatus.DOWNLOADED);
        long drafts = documentsRepository.countByUser_IdAndDocStatus(user.getId(), DocStatus.DRAFT);
        long submitted = documentsRepository.countByUser_IdAndDocStatus(user.getId(), DocStatus.SUBMITTED);
        return new DocumentStatsDto(total, downloaded, drafts, submitted);
    }

    public Optional<DocumentDetailDto> getDocumentDetail(User user, Long documentId) {
        return documentsRepository.findByIdAndUser_Id(documentId, user.getId())
                .map(this::toDocumentDetail);
    }

    @Transactional
    public DocumentDetailDto createDocument(User user, CreateDocumentRequest request) {
        DocumentTemplate template = templateRepository.findBySlug(request.getTemplateSlug())
                .orElseThrow(() -> new IllegalArgumentException("টেমপ্লেট পাওয়া যায়নি।"));

        List<TemplateField> fields = fieldRepository.findByTemplate_IdOrderByStepAscDisplayOrderAsc(template.getId());
        Map<String, String> fieldValues = request.getFieldValues() != null
                ? new HashMap<>(request.getFieldValues())
                : new HashMap<>();

        validateRequiredFields(fields, fieldValues, request.isSaveAsDraft());

        GeneratedDocuments document = new GeneratedDocuments();
        document.setUser(user);
        document.setTemplate(template);
        document.setLanguage(parseLanguage(request.getLanguage()));
        document.setGenerationMethod(parseGenerationMethod(request.getGenerationMethod()));
        document.setDocStatus(request.isSaveAsDraft() ? DocStatus.DRAFT : DocStatus.GENERATED);
        document.setFormData(gson.toJson(fieldValues));

        if (request.getChatSessionId() != null) {
            chatSessionsRepository.findById(request.getChatSessionId()).ifPresent(document::setSession);
        }

        if (!request.isSaveAsDraft()) {
            document.setGeneratedContent(buildGeneratedContent(template, fields, fieldValues));
        }

        GeneratedDocuments saved = documentsRepository.save(document);
        return toDocumentDetail(saved);
    }

    @Transactional
    public DocumentDetailDto updateDocument(User user, Long documentId, CreateDocumentRequest request) {
        GeneratedDocuments document = documentsRepository.findByIdAndUser_Id(documentId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("দলিল পাওয়া যায়নি।"));

        if (document.getDocStatus() != DocStatus.DRAFT) {
            throw new IllegalArgumentException("শুধুমাত্র খসড়া দলিল এডিট করা যাবে।");
        }

        DocumentTemplate template = document.getTemplate();
        List<TemplateField> fields = fieldRepository.findByTemplate_IdOrderByStepAscDisplayOrderAsc(template.getId());
        
        Map<String, String> fieldValues = request.getFieldValues() != null
                ? new HashMap<>(request.getFieldValues())
                : new HashMap<>();

        validateRequiredFields(fields, fieldValues, request.isSaveAsDraft());

        document.setLanguage(parseLanguage(request.getLanguage()));
        document.setGenerationMethod(parseGenerationMethod(request.getGenerationMethod()));
        document.setDocStatus(request.isSaveAsDraft() ? DocStatus.DRAFT : DocStatus.GENERATED);
        document.setFormData(gson.toJson(fieldValues));

        if (!request.isSaveAsDraft()) {
            document.setGeneratedContent(buildGeneratedContent(template, fields, fieldValues));
        }

        GeneratedDocuments saved = documentsRepository.save(document);
        return toDocumentDetail(saved);
    }

    @Transactional
    public Optional<DocumentDetailDto> updateDocumentStatus(User user, Long documentId, String status) {
        return documentsRepository.findByIdAndUser_Id(documentId, user.getId()).map(doc -> {
            doc.setDocStatus(parseDocStatus(status));
            return toDocumentDetail(documentsRepository.save(doc));
        });
    }

    @Transactional
    public boolean deleteDocument(User user, Long documentId) {
        return documentsRepository.findByIdAndUser_Id(documentId, user.getId()).map(doc -> {
            documentsRepository.delete(doc);
            return true;
        }).orElse(false);
    }

    public byte[] downloadDocumentPdf(User user, Long documentId) throws Exception {
        GeneratedDocuments doc = documentsRepository.findByIdAndUser_Id(documentId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("দলিল পাওয়া যায়নি।"));

        if (doc.getGeneratedContent() == null || doc.getGeneratedContent().isBlank()) {
            throw new IllegalStateException("দলিল এখনো তৈরি হয়নি।");
        }

        documentsRepository.save(markDownloaded(doc));
        return pdfService.generatePdf(doc.getTemplate().getNameBn(), doc.getGeneratedContent());
    }

    private GeneratedDocuments markDownloaded(GeneratedDocuments doc) {
        if (doc.getDocStatus() == DocStatus.GENERATED) {
            doc.setDocStatus(DocStatus.DOWNLOADED);
        }
        return doc;
    }

    private void validateRequiredFields(List<TemplateField> fields, Map<String, String> values, boolean draft) {
        if (draft) {
            return;
        }
        List<String> missing = fields.stream()
                .filter(TemplateField::isRequired)
                .map(TemplateField::getFieldKey)
                .filter(key -> {
                    String value = values.get(key);
                    return value == null || value.isBlank();
                })
                .collect(Collectors.toList());
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("প্রয়োজনীয় তথ্য পূরণ করা হয়নি: " + String.join(", ", missing));
        }
    }

    private String buildGeneratedContent(DocumentTemplate template, List<TemplateField> fields, Map<String, String> values) {
        StringBuilder content = new StringBuilder();
        content.append("বরাবর\n").append(nullSafe(template.getAddressedTo())).append("\n\n");
        content.append("বিষয়: ").append(nullSafe(template.getNameBn())).append("\n\n");
        content.append("জনাব,\n\n");
        content.append("বিনীত নিবেদন এই যে, আমি একজন আইন-মান্যকারী নাগরিক। ");
        content.append("নিম্নলিখিত বিষয়ে আপনার দৃষ্টি আকর্ষণ করতে চাই।\n\n");

        for (TemplateField field : fields) {
            String value = nullSafe(values.get(field.getFieldKey()));
            if (!value.isBlank()) {
                content.append(field.getLabelBn()).append(": ").append(value).append("\n");
            }
        }

        content.append("\nঅতএব, মহোদয়ের নিকট বিনীত অনুরোধ, উপরোক্ত বিষয়ে যথাযথ ব্যবস্থা গ্রহণ করে ");
        content.append("আমাকে বাধিত করবেন।\n\n");
        content.append("বিনীত,\n");
        content.append(nullSafe(values.getOrDefault("applicant_name", "[আবেদনকারীর নাম]"))).append("\n");
        content.append(nullSafe(values.getOrDefault("applicant_address", "[ঠিকানা]"))).append("\n");

        String dateValue = firstNonBlank(
                values.get("notice_date"),
                values.get("complaint_date"),
                values.get("gd_date")
        );
        content.append(dateValue.isBlank() ? "[তারিখ]" : dateValue);

        return content.toString();
    }

    private List<TemplateFieldDto> getTemplateFields(Short templateId) {
        return fieldRepository.findByTemplate_IdOrderByStepAscDisplayOrderAsc(templateId).stream()
                .map(this::toFieldDto)
                .collect(Collectors.toList());
    }

    private TemplateSummaryDto toTemplateSummary(DocumentTemplate template) {
        TemplateSummaryDto dto = new TemplateSummaryDto();
        copyTemplateSummary(template, dto);
        return dto;
    }

    private void copyTemplateSummary(DocumentTemplate template, TemplateSummaryDto dto) {
        dto.setId(template.getId());
        dto.setSlug(template.getSlug());
        dto.setNameBn(template.getNameBn());
        dto.setNameEn(template.getNameEn());
        dto.setCategory(template.getCategory() != null ? template.getCategory().getNameBn() : null);
        dto.setAddressedTo(template.getAddressedTo());
        dto.setLegalBasis(template.getLegalBasis());
        dto.setDescription(template.getDescriptionBn());
        dto.setFieldCount((int) fieldRepository.countByTemplate_Id(template.getId()));
        dto.setMvp(template.isMvp());
        dto.setIconBg(template.getIconBg());
        dto.setIconColor(template.getIconColor());
    }

    private TemplateFieldDto toFieldDto(TemplateField field) {
        TemplateFieldDto dto = new TemplateFieldDto();
        dto.setId(field.getId());
        dto.setFieldKey(field.getFieldKey());
        dto.setLabelBn(field.getLabelBn());
        dto.setLabelEn(field.getLabelEn());
        dto.setPlaceholderBn(field.getPlaceholderBn());
        dto.setHintBn(field.getHintBn());
        dto.setFieldType(field.getFieldType().name().toLowerCase());
        dto.setSelectOptions(parseOptions(field.getSelectOptions()));
        dto.setRequired(field.isRequired());
        dto.setCanPrefillFromChat(field.isCanPrefillFromChat());
        dto.setStep(field.getStep());
        dto.setDisplayOrder(field.getDisplayOrder());
        return dto;
    }

    private DocumentSummaryDto toDocumentSummary(GeneratedDocuments doc) {
        DocumentSummaryDto dto = new DocumentSummaryDto();
        dto.setId(doc.getId());
        dto.setTemplateSlug(doc.getTemplate().getSlug());
        dto.setName(doc.getTemplate().getNameBn());
        dto.setStatus(doc.getDocStatus().name().toLowerCase());
        dto.setGenerationMethod(doc.getGenerationMethod().name().toLowerCase());
        dto.setLanguage(doc.getLanguage().name().toLowerCase());
        dto.setFormat(doc.getFileFormat().name().toLowerCase());
        dto.setCreatedAt(doc.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        dto.setIconBg(doc.getTemplate().getIconBg());
        dto.setIconColor(doc.getTemplate().getIconColor());
        return dto;
    }

    private DocumentDetailDto toDocumentDetail(GeneratedDocuments doc) {
        DocumentDetailDto dto = new DocumentDetailDto();
        DocumentSummaryDto summary = toDocumentSummary(doc);
        dto.setId(summary.getId());
        dto.setTemplateSlug(summary.getTemplateSlug());
        dto.setName(summary.getName());
        dto.setStatus(summary.getStatus());
        dto.setGenerationMethod(summary.getGenerationMethod());
        dto.setLanguage(summary.getLanguage());
        dto.setFormat(summary.getFormat());
        dto.setCreatedAt(summary.getCreatedAt());
        dto.setIconBg(summary.getIconBg());
        dto.setIconColor(summary.getIconColor());
        dto.setLegalBasis(doc.getTemplate().getLegalBasis());
        dto.setAddressedTo(doc.getTemplate().getAddressedTo());
        dto.setGeneratedContent(doc.getGeneratedContent());
        dto.setFieldValues(parseFieldValues(doc.getFormData()));
        dto.setSubmissionGuide(parseGuide(doc.getTemplate().getSubmissionGuide()));
        return dto;
    }

    private Map<String, String> parseFieldValues(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        return gson.fromJson(json, MAP_TYPE);
    }

    private Map<String, Object> parseGuide(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        return gson.fromJson(json, GUIDE_TYPE);
    }

    private List<String> parseOptions(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        return gson.fromJson(json, OPTIONS_TYPE);
    }

    private boolean matchesStatus(GeneratedDocuments doc, String statusFilter) {
        if (statusFilter == null || statusFilter.isBlank() || "all".equalsIgnoreCase(statusFilter)) {
            return true;
        }
        return doc.getDocStatus().name().equalsIgnoreCase(statusFilter);
    }

    private Language parseLanguage(String language) {
        if (language == null || language.isBlank()) {
            return Language.BN;
        }
        try {
            return Language.valueOf(language.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return Language.BN;
        }
    }

    private GenerationMethod parseGenerationMethod(String method) {
        if (method == null || method.isBlank()) {
            return GenerationMethod.STANDALONE;
        }
        try {
            return GenerationMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return GenerationMethod.STANDALONE;
        }
    }

    private DocStatus parseDocStatus(String status) {
        try {
            return DocStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("অবৈধ স্ট্যাটাস।");
        }
    }

    private String nullSafe(String value) {
        return value == null ? "" : value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
