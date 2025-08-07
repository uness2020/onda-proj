-- Rename columns in forums and forum_messages tables to use 'technicien' instead of 'user'

-- First drop foreign key constraints
ALTER TABLE forums DROP FOREIGN KEY forums_ibfk_1;
ALTER TABLE forum_messages DROP FOREIGN KEY forum_messages_ibfk_2;

-- Rename columns
ALTER TABLE forums CHANGE COLUMN created_by technicien_id BIGINT NOT NULL;
ALTER TABLE forum_messages CHANGE COLUMN user_id technicien_id BIGINT NOT NULL;

-- Recreate foreign key constraints with new column names
ALTER TABLE forums 
    ADD CONSTRAINT fk_forums_technicien 
    FOREIGN KEY (technicien_id) REFERENCES users(id);

ALTER TABLE forum_messages 
    ADD CONSTRAINT fk_forum_messages_technicien 
    FOREIGN KEY (technicien_id) REFERENCES users(id);
