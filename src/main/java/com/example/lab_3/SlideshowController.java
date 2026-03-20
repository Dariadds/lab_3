package com.example.lab_3;

import com.example.lab_3.model.ImageModel;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.util.Duration;
import java.io.File;

public class SlideshowController {
    @FXML private ImageView imageView;
    @FXML private Label positionLabel;
    @FXML private Label fileNameLabel;
    @FXML private Label fileSizeLabel;
    @FXML private Label formatWarningLabel;
    @FXML private Label filterInfoLabel;
    @FXML private Label fileDateLabel;

    @FXML private Button firstButton;
    @FXML private Button jumpBackwardButton;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Button jumpForwardButton;
    @FXML private Button lastButton;

    @FXML private ToggleButton fadeEffectButton;
    @FXML private ToggleButton scaleEffectButton;
    @FXML private ToggleButton slideEffectButton;
    @FXML private ToggleButton noEffectButton;

    @FXML private ComboBox<String> filterComboBox;
    @FXML private Label filterStatsLabel;

    @FXML private Button startSlideshowButton;
    @FXML private Button stopSlideshowButton;
    private Timeline slideshowTimeline;
    private boolean isSlideshowActive = false;
    private static final int SLIDESHOW_DELAY = 5000; // 5 секунд

    private ImageModel imageModel;
    private DirectoryChooser directoryChooser;
    private Animation currentAnimation;

    private enum TransitionEffect {
        NONE, FADE, SCALE, SLIDE
    }

    private TransitionEffect currentEffect = TransitionEffect.NONE;

    @FXML
    public void initialize() {
        imageModel = new ImageModel();
        directoryChooser = new DirectoryChooser();
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        setupFilterComboBox();
        setupSlideshowControls();

        imageModel.currentImageProperty().addListener((obs, oldFile, newFile) -> {
            if (newFile != null) {
                if (currentEffect != TransitionEffect.NONE && oldFile != null) {
                    changeImage(oldFile, newFile, true);
                } else {
                    updateDisplay();
                }
            }
        });

        loadImagesFromFolder();
        setupKeyHandling();
        setupButtonHandling();
        setupEffectButtons();

        noEffectButton.setSelected(true);
    }

    //настройка элементов управления слайд-шоу
    private void setupSlideshowControls() {
        if (startSlideshowButton != null) {
            startSlideshowButton.setOnAction(event -> startSlideshow());
        }
        if (stopSlideshowButton != null) {
            stopSlideshowButton.setOnAction(event -> stopSlideshow());
        }
    }

    //запуск слайд-шоу
    private void startSlideshow() {
        if (imageModel.isEmpty()) return;
        stopSlideshow();

        slideshowTimeline = new Timeline(new KeyFrame(Duration.millis(SLIDESHOW_DELAY), event -> {
            onNext();
        }));

        slideshowTimeline.setCycleCount(Timeline.INDEFINITE);
        slideshowTimeline.play();
        isSlideshowActive = true;
        System.out.println("Слайд-шоу запущено");
    }

    //остановка слайд-шоу
    private void stopSlideshow() {
        if (slideshowTimeline != null) {
            slideshowTimeline.stop();
            slideshowTimeline = null;
        }
        isSlideshowActive = false;
        System.out.println("Слайд-шоу остановлено");
    }

    // остановка текущей анимации
    private void stopCurrentAnimation() {
        if (currentAnimation != null) {
            currentAnimation.stop();
            currentAnimation = null;
        }
    }

    // анимация исчезания
    private Animation createFadeTransition(File newFile) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), imageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(event -> {
            updateDisplay();
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), imageView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });

        return fadeOut;
    }

    // анимация масштабирования
    private Animation createScaleTransition(File newFile) {
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(300), imageView);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.5);
        scaleOut.setToY(0.5);

        scaleOut.setOnFinished(event -> {
            updateDisplay();
            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(300), imageView);
            scaleIn.setFromX(0.5);
            scaleIn.setFromY(0.5);
            scaleIn.setToX(1.0);
            scaleIn.setToY(1.0);
            scaleIn.play();
        });

        return scaleOut;
    }

    // анимация сдвига
    private Animation createSlideTransition(File newFile, boolean isForward) {
        double startX = imageView.getTranslateX();
        double endX = isForward ? -imageView.getFitWidth() : imageView.getFitWidth();

        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), imageView);
        slideOut.setFromX(startX);
        slideOut.setToX(endX);

        slideOut.setOnFinished(event -> {
            imageView.setTranslateX(isForward ? imageView.getFitWidth() : -imageView.getFitWidth());
            updateDisplay();
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), imageView);
            slideIn.setFromX(imageView.getTranslateX());
            slideIn.setToX(0);
            slideIn.play();
        });

        return slideOut;
    }

    // применение эффекта перехода
    private void applyTransition(File newFile, boolean isForward) {
        stopCurrentAnimation();

        switch (currentEffect) {
            case FADE:
                currentAnimation = createFadeTransition(newFile);
                break;
            case SCALE:
                currentAnimation = createScaleTransition(newFile);
                break;
            case SLIDE:
                currentAnimation = createSlideTransition(newFile, isForward);
                break;
            default:
                updateDisplay();
                return;
        }

        if (currentAnimation != null) {
            currentAnimation.play();
        }
    }

    private void changeImage(File oldFile, File newFile, boolean isForward) {
        if (newFile == null || newFile.equals(oldFile)) return;

        if (!ImageLoader.isFormatSupported(newFile)) {
            formatWarningLabel.setText("Формат не поддерживается: " + newFile.getName());
            updateDisplay();
            return;
        } else {
            formatWarningLabel.setText("");
        }

        if (currentEffect != TransitionEffect.NONE) {
            applyTransition(newFile, isForward);
        } else {
            updateDisplay();
        }
    }

    private void setupFilterComboBox() {
        filterComboBox.setItems(imageModel.getAvailableFilters());
        filterComboBox.setValue("ALL");

        filterComboBox.setOnAction(event -> {
            String selectedFilter = filterComboBox.getValue();
            if (selectedFilter != null) {
                applyFilter(selectedFilter);
            }
        });

        filterComboBox.setTooltip(new Tooltip("Выберите тип изображений для отображения"));
    }

    private void applyFilter(String filter) {
        imageModel.setFilter(filter);
        updateFilterInfo();

        if (!imageModel.isEmpty()) {
            updateDisplay();
            stopSlideshow();
            System.out.println("Применен фильтр: " + filter +
                    ", показано: " + imageModel.getTotalCount() + " изображений");
        } else {
            clearDisplay();
            stopSlideshow();
            System.out.println("Фильтр " + filter + " не дал результатов");
        }
    }

    private void updateFilterInfo() {
        String filter = filterComboBox.getValue();
        int count = imageModel.getTotalCount();

        if ("ALL".equals(filter)) {
            filterInfoLabel.setText("Все изображения: " + count);
            filterStatsLabel.setText("Все форматы");
        } else {
            filterInfoLabel.setText("Фильтр: " + filter + " - " + count + " файлов");
            filterStatsLabel.setText("Показаны только " + filter);
        }
    }

    private void loadImagesFromFolder() {
        try {
            File imagesDir = new File("images");
            if (!imagesDir.exists()) {
                imagesDir = new File(System.getProperty("user.dir") + "/images");
            }

            if (imagesDir.exists() && imagesDir.isDirectory()) {
                imageModel.loadDirectory(imagesDir);
                if (!imageModel.isEmpty()) {
                    updateDisplay();
                    updateFilterInfo();
                    System.out.println("Загружено изображений: " + imageModel.getTotalCount());
                } else {
                    clearDisplay();
                }
            } else {
                clearDisplay();
            }
        } catch (Exception e) {
            e.printStackTrace();
            clearDisplay();
        }
    }

    // обновление всех элементов интерфейса
    private void updateDisplay() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();

            if (!ImageLoader.isFormatSupported(currentFile)) {
                formatWarningLabel.setText("Формат не поддерживается: " + currentFile.getName());
            } else {
                formatWarningLabel.setText("");
            }

            ImageLoader.setImageToView(imageView, currentFile);

            fileNameLabel.setText("Файл: " + imageModel.getCurrentFileName());
            fileSizeLabel.setText("Размер: " + formatFileSize(imageModel.getCurrentFileSize()));
            fileDateLabel.setText(imageModel.getCurrentFileDate());
            positionLabel.setText(imageModel.getPositionString());
            updateFilterInfo();
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
    }

    private void clearDisplay() {
        imageView.setImage(null);
        fileNameLabel.setText("Нет изображений");
        fileSizeLabel.setText("");
        fileDateLabel.setText("");
        positionLabel.setText("0 из 0");
        formatWarningLabel.setText("");
        filterInfoLabel.setText("Нет изображений");
        filterStatsLabel.setText("");
        stopSlideshow();
    }

    private void setupEffectButtons() {
        ToggleGroup effectGroup = new ToggleGroup();
        noEffectButton.setToggleGroup(effectGroup);
        fadeEffectButton.setToggleGroup(effectGroup);
        scaleEffectButton.setToggleGroup(effectGroup);
        slideEffectButton.setToggleGroup(effectGroup);

        noEffectButton.setSelected(true);

        noEffectButton.setOnAction(event -> currentEffect = TransitionEffect.NONE);
        fadeEffectButton.setOnAction(event -> currentEffect = TransitionEffect.FADE);
        scaleEffectButton.setOnAction(event -> currentEffect = TransitionEffect.SCALE);
        slideEffectButton.setOnAction(event -> currentEffect = TransitionEffect.SLIDE);
    }

    private void setupButtonHandling() {
        firstButton.setOnAction(event -> onFirst());
        jumpBackwardButton.setOnAction(event -> jumpBackward());
        previousButton.setOnAction(event -> onPrev());
        nextButton.setOnAction(event -> onNext());
        jumpForwardButton.setOnAction(event -> jumpForward());
        lastButton.setOnAction(event -> onLast());
    }

    private void setupKeyHandling() {
        imageView.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (imageModel.isEmpty()) return;

                    switch (event.getCode()) {
                        case RIGHT:
                        case D:
                            onNext();

                            break;
                        case LEFT:
                        case A:
                            onPrev();

                            break;
                        case HOME:
                            onFirst();

                            break;
                        case END:
                            onLast();

                            break;
                    }
                });
            }
        });
    }

    @FXML
    private void selectFolder() {
        File selectedDirectory = directoryChooser.showDialog(null);
        if (selectedDirectory != null) {
            imageModel.loadDirectory(selectedDirectory);
            stopSlideshow();
            if (!imageModel.isEmpty()) {
                updateDisplay();
                filterComboBox.setValue("ALL");
            } else {
                clearDisplay();
            }
        }
    }

    @FXML
    private void onNext() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            imageModel.nextImage();
            changeImage(currentFile, imageModel.getCurrentImage(), true);

        }
    }

    @FXML
    private void onPrev() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            imageModel.previousImage();
            changeImage(currentFile, imageModel.getCurrentImage(), false);

        }
    }

    @FXML
    private void onFirst() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            imageModel.firstImage();
            changeImage(currentFile, imageModel.getCurrentImage(), true);

        }
    }

    @FXML
    private void onLast() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            imageModel.lastImage();
            changeImage(currentFile, imageModel.getCurrentImage(), true);

        }
    }

    @FXML
    private void jumpForward() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            for (int i = 0; i < 2; i++) {
                imageModel.nextImage();
            }
            changeImage(currentFile, imageModel.getCurrentImage(), true);

        }
    }

    @FXML
    private void jumpBackward() {
        if (!imageModel.isEmpty()) {
            File currentFile = imageModel.getCurrentImage();
            for (int i = 0; i < 2; i++) {
                imageModel.previousImage();
            }
            changeImage(currentFile, imageModel.getCurrentImage(), false);

        }
    }
}