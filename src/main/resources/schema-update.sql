-- Make message_id nullable so PDF chunks can be saved without a chat message
ALTER TABLE rag_sources MODIFY COLUMN message_id BIGINT NULL;
