
package com.smartlostfound.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import javax.imageio.ImageIO;

public class ImageSimilarityService {

    private static final int IMAGE_SIZE = 32;
    private static final int HASH_SIZE = 8;

    public Double calculateSimilarity(String firstPath, String secondPath) {

        if (firstPath == null || firstPath.isBlank()
                || secondPath == null || secondPath.isBlank()) {
            return null;
        }

        try {
            File firstFile = new File(firstPath);
            File secondFile = new File(secondPath);

            if (!firstFile.isFile() || !secondFile.isFile()) {
                return null;
            }

            BufferedImage firstImage = ImageIO.read(firstFile);
            BufferedImage secondImage = ImageIO.read(secondFile);

            if (firstImage == null || secondImage == null) {
                return null;
            }

            long firstHash = calculatePerceptualHash(firstImage);
            long secondHash = calculatePerceptualHash(secondImage);

            int differentBits = Long.bitCount(firstHash ^ secondHash);

            return 100.0 * (64 - differentBits) / 64;

        } catch (IOException | RuntimeException e) {
            // An unreadable image should not interrupt matching.
            return null;
        }
    }

    private long calculatePerceptualHash(BufferedImage original) {

        BufferedImage resized = new BufferedImage(
                IMAGE_SIZE,
                IMAGE_SIZE,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = resized.createGraphics();

        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, IMAGE_SIZE, IMAGE_SIZE);

        graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        graphics.drawImage(
                original,
                0,
                0,
                IMAGE_SIZE,
                IMAGE_SIZE,
                null
        );

        graphics.dispose();

        double[][] pixels = new double[IMAGE_SIZE][IMAGE_SIZE];

        for (int y = 0; y < IMAGE_SIZE; y++) {
            for (int x = 0; x < IMAGE_SIZE; x++) {

                Color color = new Color(resized.getRGB(x, y));

                pixels[y][x] =
                        0.299 * color.getRed()
                        + 0.587 * color.getGreen()
                        + 0.114 * color.getBlue();
            }
        }

        double[][] coefficients =
                new double[HASH_SIZE][HASH_SIZE];

        // Calculate the low-frequency DCT coefficients.
        for (int u = 0; u < HASH_SIZE; u++) {
            for (int v = 0; v < HASH_SIZE; v++) {

                double sum = 0;

                for (int y = 0; y < IMAGE_SIZE; y++) {
                    for (int x = 0; x < IMAGE_SIZE; x++) {

                        sum += pixels[y][x]
                                * Math.cos(
                                    ((2 * x + 1) * u * Math.PI)
                                    / (2 * IMAGE_SIZE)
                                )
                                * Math.cos(
                                    ((2 * y + 1) * v * Math.PI)
                                    / (2 * IMAGE_SIZE)
                                );
                    }
                }

                coefficients[u][v] = sum;
            }
        }

        // Find the median without the DC coefficient.
        double[] values = new double[63];
        int index = 0;

        for (int u = 0; u < HASH_SIZE; u++) {
            for (int v = 0; v < HASH_SIZE; v++) {

                if (u == 0 && v == 0) {
                    continue;
                }

                values[index++] = coefficients[u][v];
            }
        }

        Arrays.sort(values);

        double median = values[values.length / 2];

        // Build the 64-bit perceptual hash.
        long hash = 0;

        for (int u = 0; u < HASH_SIZE; u++) {
            for (int v = 0; v < HASH_SIZE; v++) {

                hash <<= 1;

                if (coefficients[u][v] >= median) {
                    hash |= 1;
                }
            }
        }

        return hash;
    }
}
