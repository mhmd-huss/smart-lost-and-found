
package com.smartlostfound.util;

import javafx.animation.FadeTransition;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ImageLoader {

    private static final Map<String, Image> CACHE =
            new ConcurrentHashMap<>();

    private static final ExecutorService EXECUTOR =
            Executors.newFixedThreadPool(3, runnable -> {
                Thread thread = new Thread(runnable, "image-loader");
                thread.setDaemon(true);
                return thread;
            });

    private ImageLoader() {
    }

    public static void load(ImageView imageView, String imagePath) {

        if (imageView == null) {
            return;
        }

        if (imagePath == null || imagePath.isBlank()) {
            imageView.setUserData(null);
            imageView.setImage(null);
            imageView.setOpacity(1);
            return;
        }

        String path = imagePath.trim();

        // Identify the latest requested image.
        imageView.setUserData(path);

        // Use cached images immediately.
        Image cachedImage = CACHE.get(path);

        if (cachedImage != null) {
            displayImage(imageView, path, cachedImage);
            return;
        }

        imageView.setImage(null);
        imageView.setOpacity(0);

        Task<Image> task = new Task<>() {

            @Override
            protected Image call() {

                File file = new File(path);

                if (!file.isFile()) {
                    return null;
                }

                Image image = new Image(file.toURI().toString());

                if (image.isError() ||
                        image.getWidth() <= 0 ||
                        image.getHeight() <= 0) {
                    return null;
                }

                return image;
            }
        };

        task.setOnSucceeded(event -> {

            Image image = task.getValue();

            if (image == null) {
                imageView.setOpacity(1);
                return;
            }

            CACHE.put(path, image);

            displayImage(imageView, path, image);
        });

        task.setOnFailed(event -> imageView.setOpacity(1));

        EXECUTOR.execute(task);
    }

    private static void displayImage(
            ImageView imageView,
            String path,
            Image image) {

        // Prevent an older request from replacing a newer image.
        if (!path.equals(imageView.getUserData())) {
            return;
        }

        imageView.setImage(image);
        imageView.setOpacity(0);

        FadeTransition fade = new FadeTransition(
                Duration.millis(250),
                imageView
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
