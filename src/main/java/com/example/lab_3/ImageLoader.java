package com.example.lab_3;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class ImageLoader {

    public static Image loadFromFile(File file) {
        if (file == null || !file.exists()) {
            System.err.println("Файл не существует: " + (file != null ? file.getPath() : "null"));
            return null;
        }

        if (!isFormatSupported(file)) {
            System.err.println("Формат не поддерживается JavaFX: " + file.getName());
            return null;
        }

        try (InputStream is = new FileInputStream(file)) {
            Image image = new Image(is, 800, 600, true, true);

            if (image.isError()) {
                System.err.println("Ошибка при загрузке изображения: " + file.getName());
                return null;
            }

            System.out.println("Изображение загружено: " + file.getName() +
                    ", размер: " + image.getWidth() + "x" + image.getHeight());
            return image;

        } catch (Exception e) {
            System.err.println("Ошибка загрузки изображения: " + file.getName());
            e.printStackTrace();
            return null;
        }
    }

    public static boolean isFormatSupported(File file) {
        if (file == null) return false;
        String name = file.getName().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                name.endsWith(".png") || name.endsWith(".gif") ||
                name.endsWith(".bmp");
    }

    public static void setImageToView(ImageView imageView, File file) {
        if (imageView == null) {
            System.err.println("ImageView равен null");
            return;
        }

        try {
            Image image = loadFromFile(file);
            if (image != null && !image.isError()) {
                imageView.setImage(image);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                imageView.setCache(true);
            } else {
                imageView.setImage(null);
                System.err.println("Не удалось загрузить изображение: " + (file != null ? file.getName() : "null"));
            }
        } catch (Exception e) {
            imageView.setImage(null);
            System.err.println("Ошибка установки изображения в ImageView");
            e.printStackTrace();
        }
    }
}