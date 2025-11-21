package com.pdfmanagerai.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.pdfmanagerai.database.entities.Document;
import com.pdfmanagerai.repositories.DocumentRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the Timeline screen.
 * Manages the state and data for displaying the list of all documents.
 */
public class TimelineViewModel extends AndroidViewModel {

    private final DocumentRepository repository;
    private final LiveData<List<Document>> allDocumentsSource;
    private final MutableLiveData<List<Document>> documents = new MutableLiveData<>();
    private final Observer<List<Document>> sourceObserver;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public TimelineViewModel(Application application) {
        super(application);
        this.repository = new DocumentRepository(application);
        this.allDocumentsSource = repository.getAllDocuments();
        
        sourceObserver = docList -> documents.postValue(docList);
        this.allDocumentsSource.observeForever(sourceObserver);
    }

    /**
     * Get documents to display, can be the full list or a filtered list.
     */
    public LiveData<List<Document>> getDocuments() {
        return documents;
    }

    /**
     * Resets the document list to show all documents.
     */
    public void loadAllDocuments() {
        documents.setValue(allDocumentsSource.getValue());
    }

    /**
     * Filters the document list based on a search query.
     * @param query The text to search for in document titles.
     */
    public void searchDocuments(String query) {
        List<Document> all = allDocumentsSource.getValue();
        if (query == null || query.isEmpty()) {
            documents.setValue(all);
            return;
        }
        if (all == null) {
            documents.setValue(new ArrayList<>());
            return;
        }

        List<Document> filteredList = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase();
        for (Document doc : all) {
            if (doc.getTitle().toLowerCase().contains(lowerCaseQuery)) {
                filteredList.add(doc);
            }
        }
        documents.setValue(filteredList);
    }

    /**
     * Delete a document.
     */
    public void deleteDocument(int documentId) {
        repository.deleteDocument(documentId);
    }

    /**
     * Get loading status.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Get error messages.
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Set error message.
     */
    public void setErrorMessage(String message) {
        errorMessage.setValue(message);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        allDocumentsSource.removeObserver(sourceObserver);
    }
}
