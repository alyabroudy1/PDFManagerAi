package com.pdfmanagerai.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.pdfmanagerai.database.daos.AIModelDAO;
import com.pdfmanagerai.database.daos.ChatMessageDAO;
import com.pdfmanagerai.database.daos.DocumentDAO;
import com.pdfmanagerai.database.daos.ParsedContentDAO;
import com.pdfmanagerai.database.entities.ChatMessage;
import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.database.entities.ParsedContent;
import com.pdfmanagerai.models.AIModel;

/**
 * Room Database class for the PDF Manager AI application.
 * Provides access to all DAOs and manages the database lifecycle.
 */
@Database(
    entities = {Document.class, ParsedContent.class, ChatMessage.class, AIModel.class},
    version = 2, // Incremented version for schema change
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract DocumentDAO documentDAO();
    public abstract ParsedContentDAO parsedContentDAO();
    public abstract ChatMessageDAO chatMessageDAO();
    public abstract AIModelDAO aiModelDAO(); // Added AIModelDAO

    /**
     * Singleton pattern to ensure only one instance of the database exists.
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "pdf_manager_ai_db"
                        )
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
