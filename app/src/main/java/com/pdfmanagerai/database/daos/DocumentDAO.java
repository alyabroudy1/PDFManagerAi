package com.pdfmanagerai.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;

import com.pdfmanagerai.database.entities.Document;

import java.util.List;

/**
 * Data Access Object (DAO) for Document entity.
 * Provides methods to perform CRUD operations on documents.
 */
@Dao
public interface DocumentDAO {

    @Insert
    long insert(Document document);

    @Update
    void update(Document document);

    @Delete
    void delete(Document document);

    @Query("SELECT * FROM documents WHERE id = :id")
    LiveData<Document> getDocumentById(int id);

    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    LiveData<List<Document>> getAllDocuments();

    @Query("SELECT * FROM documents WHERE groupId = :groupId ORDER BY createdAt DESC")
    LiveData<List<Document>> getDocumentsByGroup(int groupId);

    @Query("DELETE FROM documents WHERE id = :id")
    void deleteDocumentById(int id);

    @Query("SELECT COUNT(*) FROM documents")
    LiveData<Integer> getDocumentCount();
}
