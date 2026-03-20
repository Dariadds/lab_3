package com.example.lab_3.model;

public interface Iterator {
    boolean hasNext(); // Есть ли следующий элемент
    Object next(); // Получить следующий элемент
    Object preview(); // Получить предыдущий элемент
    boolean hasPreview(); // Есть ли предыдущий элемент?
}