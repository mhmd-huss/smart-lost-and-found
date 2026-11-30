
package com.smartlostfound.service;

import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import com.smartlostfound.model.ItemReport;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.WritableImage;

public class QRCodeService {

    private static final int QR_SIZE = 600;

    // Existing method retained for compatibility.
    public WritableImage generateQRCode(String referenceCode)
            throws WriterException {

        if (referenceCode == null || referenceCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Reference code cannot be empty.");
        }

        return createQRCode(referenceCode);
    }

    // New method: encodes the complete public report details.
    public WritableImage generateQRCode(ItemReport report)
            throws WriterException {

        if (report == null) {
            throw new IllegalArgumentException(
                    "Report cannot be empty.");
        }

        StringBuilder content = new StringBuilder();

        content.append("SMART LOST & FOUND\n");
        content.append("====================\n\n");

        content.append("Report Type: ")
                .append(report.getReportType() == null
                        ? "Not specified"
                        : report.getReportType().name())
                .append("\n");

        content.append("Reference Code: ")
                .append(safeText(report.getReferenceCode()))
                .append("\n\n");

        content.append("ITEM DETAILS\n");
        content.append("--------------------\n");

        content.append("Title: ")
                .append(safeText(report.getTitle()))
                .append("\n");

        content.append("Category: ")
                .append(report.getCategory() == null
                        ? "Not specified"
                        : safeText(report.getCategory().getName()))
                .append("\n");

        content.append("Color: ")
                .append(safeText(report.getColor()))
                .append("\n");

        content.append("Brand: ")
                .append(safeText(report.getBrand()))
                .append("\n");

        content.append("Date: ")
                .append(report.getItemDate() == null
                        ? "Not specified"
                        : report.getItemDate().toString())
                .append("\n");

        content.append("Location: ")
                .append(safeText(report.getLocation()))
                .append("\n");

        content.append("Status: ")
                .append(report.getStatus() == null
                        ? "Not specified"
                        : report.getStatus().name())
                .append("\n\n");

        content.append("DESCRIPTION\n");
        content.append("--------------------\n");
        content.append(safeText(report.getDescription()))
                .append("\n\n");

        content.append("DISTINGUISHING FEATURES\n");
        content.append("--------------------\n");
        content.append(safeText(
                report.getDistinguishingFeatures()));

        return createQRCode(content.toString());
    }

    private WritableImage createQRCode(String content)
            throws WriterException {

        QRCodeWriter writer = new QRCodeWriter();

        Map<EncodeHintType, Object> hints =
                new EnumMap<>(EncodeHintType.class);

        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(
                EncodeHintType.ERROR_CORRECTION,
                ErrorCorrectionLevel.M
        );
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = writer.encode(
                content,
                BarcodeFormat.QR_CODE,
                QR_SIZE,
                QR_SIZE,
                hints
        );

        WritableImage image =
                new WritableImage(QR_SIZE, QR_SIZE);

        for (int x = 0; x < QR_SIZE; x++) {
            for (int y = 0; y < QR_SIZE; y++) {
                image.getPixelWriter().setArgb(
                        x,
                        y,
                        matrix.get(x, y)
                                ? 0xFF000000
                                : 0xFFFFFFFF
                );
            }
        }

        return image;
    }

    private String safeText(String value) {
        return value == null || value.isBlank()
                ? "Not specified"
                : value.trim();
    }

    public void saveQRCode(WritableImage image, File file)
            throws IOException {

        if (image == null || file == null) {
            throw new IllegalArgumentException(
                    "Image and destination file are required.");
        }

        boolean saved = ImageIO.write(
                SwingFXUtils.fromFXImage(image, null),
                "png",
                file
        );

        if (!saved) {
            throw new IOException("Could not save QR code as PNG.");
        }
    }
}
