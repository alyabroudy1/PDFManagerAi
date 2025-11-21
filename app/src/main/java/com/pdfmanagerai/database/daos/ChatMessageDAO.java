package com.pdfmanagerai.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.lifecycle.LiveData;

import com.pdfmanagerai.database.entities.ChatMessage;

import java.util.List;

/**
 * Data Access Object (DAO) for ChatMessage entity.
 * Provides methods to perform CRUD operations on chat messages.
 */
@Dao
public interface ChatMessageDAO {

    @Insert
    long insert(ChatMessage chatMessage);

    @Delete
    void delete(ChatMessage chatMessage);

    @Query("SELECT * FROM chat_messages WHERE document_id = :documentId ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getMessagesByDocumentId(int documentId);

    @Query("SELECT * FROM chat_messages WHERE document_id = :documentId ORDER BY timestamp ASC")
    List<ChatMessage> getMessagesByDocumentIdSync(int documentId);

    @Query("DELETE FROM chat_messages WHERE document_id = :documentId")
    void deleteByDocumentId(int documentId);

    @Query("SELECT COUNT(*) FROM chat_messages WHERE document_id = :documentId")
    LiveData<Integer> getMessageCount(int documentId);
}
