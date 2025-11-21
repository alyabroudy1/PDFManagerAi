package com.pdfmanagerai.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.pdfmanagerai.repositories.ModelRepository;
import com.pdfmanagerai.services.ModelManager;

/**
 * Factory for creating ModelGalleryViewModel instances.
 * Provides dependencies to the ViewModel constructor.
 */
public class ModelGalleryViewModelFactory implements ViewModelProvider.Factory {
    private Application application;
    private ModelManager modelManager;
    private ModelRepository modelRepository;

    public ModelGalleryViewModelFactory(Application application, ModelManager modelManager,
                                      ModelRepository modelRepository) {
        this.application = application;
        this.modelManager = modelManager;
        this.modelRepository = modelRepository;
    }

    @NonNull
    @Override
    public <T extends androidx.lifecycle.ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ModelGalleryViewModel.class)) {
            return (T) new ModelGalleryViewModel(application, modelManager, modelRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
