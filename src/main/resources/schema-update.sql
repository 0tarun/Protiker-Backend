-- Make message_id nullable so PDF chunks can be saved without a chat message
ALTER TABLE rag_sources MODIFY COLUMN message_id BIGINT NULL;

-- Document template visual + submission guide metadata
ALTER TABLE document_templates ADD COLUMN IF NOT EXISTS icon_bg VARCHAR(20);
ALTER TABLE document_templates ADD COLUMN IF NOT EXISTS icon_color VARCHAR(20);
ALTER TABLE document_templates ADD COLUMN IF NOT EXISTS submission_guide JSON;

-- Template field UX metadata
ALTER TABLE template_fields ADD COLUMN IF NOT EXISTS placeholder_bn VARCHAR(200);
ALTER TABLE template_fields ADD COLUMN IF NOT EXISTS hint_bn VARCHAR(300);
ALTER TABLE template_fields ADD COLUMN IF NOT EXISTS step SMALLINT NOT NULL DEFAULT 1;

-- Generated document payload
ALTER TABLE generated_documents ADD COLUMN IF NOT EXISTS form_data JSON;
ALTER TABLE generated_documents ADD COLUMN IF NOT EXISTS generated_content LONGTEXT;
