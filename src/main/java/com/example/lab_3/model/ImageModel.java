package com.example.lab_3.model;

import javafx.beans.property.*;
import javafx.collections.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

public class ImageModel {
    private final ObservableList<File> allImages = FXCollections.observableArrayList();
    private final ObservableList<File> filteredImages = FXCollections.observableArrayList();
    private final ObjectProperty<File> currentImage = new SimpleObjectProperty<>();
    private final IntegerProperty currentIndex = new SimpleIntegerProperty(0);
    private final StringProperty currentFilter = new SimpleStringProperty("ALL");
    private final ObservableList<String> availableFilters = FXCollections.observableArrayList();

    private ImageCollection imageCollection;
    private Iterator iterator;

    public ImageModel() {
        availableFilters.addAll("ALL", "JPG", "PNG", "GIF", "BMP");
        currentFilter.addListener((obs, old, newFilter) -> applyFilter());
    }

    public void loadDirectory(File directory) {
        allImages.clear();

        imageCollection = new ImageCollection(directory);

        for (int i = 0; i < imageCollection.size(); i++) {
            File file = imageCollection.getFile(i);
            if (file != null) {
                allImages.add(file);
            }
        }
        applyFilter();
    }

    private void applyFilter() {
        File currentFileBeforeFilter = currentImage.get();

        filteredImages.clear();

        for (File file : allImages) {
            if (shouldInclude(file)) {
                filteredImages.add(file);
            }
        }

        if (imageCollection != null) { // новый итератор для отфил. списка
            iterator = imageCollection.getIteratorForList(new ArrayList<>(filteredImages));
        }

        if (!filteredImages.isEmpty()) {
            if (currentFileBeforeFilter != null && filteredImages.contains(currentFileBeforeFilter)) {
                int newIndex = filteredImages.indexOf(currentFileBeforeFilter);
                currentIndex.set(newIndex);
                currentImage.set(currentFileBeforeFilter);
                syncIteratorWithIndex(newIndex);
            } else {
                setCurrentImage(0);
            }
        } else {
            currentImage.set(null);
            currentIndex.set(0);
        }
    }

    private boolean shouldInclude(File file) {
        String filter = currentFilter.get();
        if ("ALL".equals(filter)) return true;

        String name = file.getName().toLowerCase();

        switch (filter) {
            case "JPG":
                return name.endsWith(".jpg") || name.endsWith(".jpeg");
            case "PNG":
                return name.endsWith(".png");
            case "GIF":
                return name.endsWith(".gif");
            case "BMP":
                return name.endsWith(".bmp");
            default:
                return true;
        }
    }

    public void setCurrentImage(int index) {
        if (index >= 0 && index < filteredImages.size()) {
            currentIndex.set(index);
            currentImage.set(filteredImages.get(index));
            syncIteratorWithIndex(index);
        }
    }

    public String getCurrentFileDate() {
        File file = currentImage.get();
        if (file != null) {
            try {
                long lastModified = file.lastModified();
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
                return "Изменен: " + sdf.format(new Date(lastModified));
            } catch (Exception e) {
                return "Дата недоступна";
            }
        }
        return "";
    }

    private void syncIteratorWithIndex(int index) {
        if (iterator != null && iterator instanceof ImageCollection.ImageFileIterator) {
            ((ImageCollection.ImageFileIterator) iterator).setCurrentIndex(index);
        }
    }

    public void nextImage() {
        if (filteredImages.isEmpty() || iterator == null) return;

        File nextFile = (File) iterator.next();
        int newIndex = filteredImages.indexOf(nextFile);
        if (newIndex >= 0) {
            currentIndex.set(newIndex);
            currentImage.set(nextFile);
        }
    }

    public void previousImage() {
        if (filteredImages.isEmpty() || iterator == null) return;

        File prevFile = (File) iterator.preview();
        int newIndex = filteredImages.indexOf(prevFile);
        if (newIndex >= 0) {
            currentIndex.set(newIndex);
            currentImage.set(prevFile);
            syncIteratorWithIndex(newIndex);
        }
    }

    public void firstImage() {
        if (!filteredImages.isEmpty() && iterator != null) {
            setCurrentImage(0);
        }
    }

    public void lastImage() {
        if (!filteredImages.isEmpty() && iterator != null) {
            setCurrentImage(filteredImages.size() - 1);
        }
    }

    public void setFilter(String filter) {
        if (availableFilters.contains(filter)) {
            currentFilter.set(filter);
        }
    }

    public ObservableList<String> getAvailableFilters() {
        return availableFilters;
    }

    public File getCurrentImage() { return currentImage.get(); }
    public ObjectProperty<File> currentImageProperty() { return currentImage; }
    public int getTotalCount() { return filteredImages.size(); }

    public String getPositionString() {
        if (filteredImages.isEmpty()) return "0 из 0";
        return (currentIndex.get() + 1) + " из " + filteredImages.size();
    }

    public String getCurrentFileName() {
        File file = currentImage.get();
        return file != null ? file.getName() : "";
    }

    public long getCurrentFileSize() {
        File file = currentImage.get();
        return file != null ? file.length() : 0;
    }

    public boolean isEmpty() {
        return filteredImages.isEmpty();
    }
}