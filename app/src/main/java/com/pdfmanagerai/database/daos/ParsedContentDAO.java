package com.pdfmanagerai.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;

import com.pdfmanagerai.database.entities.ParsedContent;

/**
 * Data Access Object (DAO) for ParsedContent entity.
 * Provides methods to perform CRUD operations on parsed content.
 */
@Dao
public interface ParsedContentDAO {

    @Insert
    long insert(ParsedContent parsedContent);

    @Update
    void update(ParsedContent parsedContent);

    @Delete
    void delete(ParsedContent parsedContent);

    @Query("SELECT * FROM parsed_content WHERE document_id = :documentId")
    LiveData<ParsedContent> getContentByDocumentId(int documentId);

    @Query("SELECT * FROM parsed_content WHERE document_id = :documentId")
    ParsedContent getContentByDocumentIdSync(int documentId);

    @Query("UPDATE parsed_content SET content = :content, status = :status WHERE document_id = :documentId")
    void updateContent(int documentId, String content, String status);

    @Query("DELETE FROM parsed_content WHERE document_id = :documentId")
    void deleteByDocumentId(int documentId);
}
