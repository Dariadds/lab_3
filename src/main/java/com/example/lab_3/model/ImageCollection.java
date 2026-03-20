package com.example.lab_3.model;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ImageCollection implements Aggregate {
    private File[] files;

    public ImageCollection(File directory) {
        if (directory != null && directory.exists() && directory.isDirectory()) {
            files = directory.listFiles((dir, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                        lower.endsWith(".png") || lower.endsWith(".gif") ||
                        lower.endsWith(".bmp");
            });

            if (files != null) {
                Arrays.sort(files, Comparator.comparing(File::getName).reversed());
            } else {
                files = new File[0];
            }
        } else {
            files = new File[0];
        }
    }

    @Override
    public Iterator getIterator() {
        return new ImageFileIterator(Arrays.asList(files));
    }

    public Iterator getIteratorForList(List<File> filteredList) {
        return new ImageFileIterator(filteredList);
    }

    public File getFile(int index) {
        if (index >= 0 && index < files.length) {
            return files[index];
        }
        return null;
    }

    public int size() {
        return files.length;
    }

    class ImageFileIterator implements Iterator {
        private List<File> fileList;
        private int currentIndex = 0;

        public ImageFileIterator(List<File> fileList) {
            this.fileList = fileList;
        }

        @Override
        public boolean hasNext() {
            return !fileList.isEmpty();
        }

        @Override
        public Object next() {
            if (fileList.isEmpty()) return null;
            currentIndex = (currentIndex + 1) % fileList.size();
            return fileList.get(currentIndex);
        }

        @Override
        public Object preview() {
            if (fileList.isEmpty()) return null;
            int prevIndex = (currentIndex - 1 + fileList.size()) % fileList.size();
            return fileList.get(prevIndex);
        }

        @Override
        public boolean hasPreview() {
            return !fileList.isEmpty();
        }

        public void setCurrentIndex(int index) {
            if (index >= 0 && index < fileList.size()) {
                currentIndex = index;
            }
        }
    }
}