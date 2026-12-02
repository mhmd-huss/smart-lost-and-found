
package com.smartlostfound.ui.components;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import com.smartlostfound.util.LanguageManager;
import java.util.Locale;

public class DashboardChart extends Region {

    private static final Color FOREST = Color.web("#183D32");
    private static final Color GOLD = Color.web("#D6AA57");
    private static final Color TEXT = Color.web("#26352E");
    private static final Color MUTED = Color.web("#78877F");
    private static final Color GRID = Color.web("#E9EAE4");

    private final Canvas canvas = new Canvas();

    private final DoubleProperty animationProgress =
            new SimpleDoubleProperty(0);

    private Map<YearMonth, int[]> monthlyData =
            new LinkedHashMap<>();

    private Timeline animation;

    public DashboardChart() {

        getChildren().add(canvas);

        setMinHeight(240);
        setPrefHeight(300);

        animationProgress.addListener(
                (observable, oldValue, newValue) -> drawChart()
        );

        widthProperty().addListener(
                (observable, oldValue, newValue) -> drawChart()
        );

        heightProperty().addListener(
                (observable, oldValue, newValue) -> drawChart()
        );

        drawChart();
    }

    // =========================================
    // SET MONTHLY DATA
    // =========================================

    public void setMonthlyReportCounts(
            Map<YearMonth, int[]> data) {

        if (data == null) {
            monthlyData = new LinkedHashMap<>();
        } else {
            monthlyData = new TreeMap<>();

            data.forEach((month, counts) -> {

                if (month != null &&
                        counts != null &&
                        counts.length >= 2) {

                    monthlyData.put(
                            month,
                            new int[]{
                                    Math.max(0, counts[0]),
                                    Math.max(0, counts[1])
                            }
                    );
                }
            });
        }

        playAnimation();
    }

    // =========================================
    // ANIMATION
    // =========================================

    private void playAnimation() {

        if (animation != null) {
            animation.stop();
        }

        animationProgress.set(0);

        animation = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(
                                animationProgress,
                                0
                        )
                ),
                new KeyFrame(
                        Duration.millis(650),
                        new KeyValue(
                                animationProgress,
                                1,
                                Interpolator.EASE_OUT
                        )
                )
        );

        animation.play();
    }

    // =========================================
    // DRAW CHART
    // =========================================

    private void drawChart() {

        double width = canvas.getWidth();
        double height = canvas.getHeight();

        if (width <= 0 || height <= 0) {
                return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.clearRect(0, 0, width, height);

        double left = 42;
        double right = 15;
        double top = 35;
        double bottom = 38;

        double chartWidth = width - left - right;
        double chartHeight = height - top - bottom;

        if (chartWidth <= 0 || chartHeight <= 0) {
                return;
        }

        drawLegend(gc, width);

        if (monthlyData.isEmpty()) {

                gc.setFill(MUTED);
                gc.setFont(Font.font("System", 13));

                gc.fillText(
                        LanguageManager.get("chart.noData"),
                        left,
                        height / 2
                );

                return;
        }

        int maximum = 0;

        for (int[] counts : monthlyData.values()) {

                maximum = Math.max(
                        maximum,
                        Math.max(counts[0], counts[1])
                );
        }

        int axisMaximum = Math.max(
                5,
                (int) Math.ceil(maximum / 5.0) * 5
        );

        if (axisMaximum == maximum) {
                axisMaximum += 5;
        }

        drawGrid(
                gc,
                left,
                top,
                chartWidth,
                chartHeight,
                axisMaximum
        );

        drawBars(
                gc,
                left,
                top,
                chartWidth,
                chartHeight,
                axisMaximum
        );
     }

    // =========================================
    // LEGEND
    // =========================================

    private void drawLegend(
                        GraphicsContext gc,
                        double width) {

                double startX = Math.max(45, width - 175);

                gc.setFont(Font.font("System", FontWeight.NORMAL, 11));

                // Lost reports
                gc.setFill(FOREST);
                gc.fillRoundRect(startX, 10, 9, 9, 3, 3);

                gc.setFill(TEXT);
                gc.fillText(
                        LanguageManager.get("chart.lost"),
                        startX + 15,
                        19
                );

                // Found reports
                gc.setFill(GOLD);
                gc.fillRoundRect(startX + 65, 10, 9, 9, 3, 3);

                gc.setFill(TEXT);
                gc.fillText(
                        LanguageManager.get("chart.found"),
                        startX + 80,
                        19
                );
        }

    // =========================================
    // GRID AND Y-AXIS
    // =========================================

    private void drawGrid(
            GraphicsContext gc,
            double left,
            double top,
            double chartWidth,
            double chartHeight,
            int maximum) {

        gc.setFont(Font.font("System", 10));
        gc.setTextAlign(javafx.scene.text.TextAlignment.RIGHT);

        for (int i = 0; i <= 5; i++) {

            double value = maximum - (maximum * i / 5.0);

            double y = top + (chartHeight * i / 5.0);

            gc.setStroke(GRID);
            gc.setLineWidth(1);

            gc.strokeLine(
                    left,
                    y,
                    left + chartWidth,
                    y
            );

            gc.setFill(MUTED);

            gc.fillText(
                    String.valueOf((int) value),
                    left - 10,
                    y + 4
            );
        }

        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
    }

    // =========================================
    // BARS AND MONTH LABELS
    // =========================================

    private void drawBars(
                        GraphicsContext gc,
                        double left,
                        double top,
                        double chartWidth,
                        double chartHeight,
                        int maximum) {

                int count = monthlyData.size();

                double groupWidth = chartWidth / count;

                double barWidth = Math.min(
                        19,
                        groupWidth * 0.27
                );

                double progress = animationProgress.get();

                Locale locale = Locale.forLanguageTag(
                        LanguageManager.getCurrentLanguage()
                );

                DateTimeFormatter monthFormat =
                        DateTimeFormatter.ofPattern("MMM", locale);

                int index = 0;

                for (Map.Entry<YearMonth, int[]> entry :
                        monthlyData.entrySet()) {

                        YearMonth month = entry.getKey();

                        int lost = entry.getValue()[0];
                        int found = entry.getValue()[1];

                        double centerX =
                                left + groupWidth * (index + 0.5);

                        double lostHeight =
                                (lost / (double) maximum)
                                        * chartHeight * progress;

                        double foundHeight =
                                (found / (double) maximum)
                                        * chartHeight * progress;

                        // Lost report bar
                        gc.setFill(FOREST);

                        gc.fillRoundRect(
                                centerX - barWidth - 2,
                                top + chartHeight - lostHeight,
                                barWidth,
                                lostHeight,
                                7,
                                7
                        );

                        // Found report bar
                        gc.setFill(GOLD);

                        gc.fillRoundRect(
                                centerX + 2,
                                top + chartHeight - foundHeight,
                                barWidth,
                                foundHeight,
                                7,
                                7
                        );

                        // Month label
                        gc.setFill(MUTED);
                        gc.setFont(Font.font("System", 10));

                        gc.fillText(
                                month.format(monthFormat),
                                centerX,
                                top + chartHeight + 22
                        );

                        index++;
                }
        }

    // =========================================
    // RESIZE
    // =========================================

    @Override
    protected void layoutChildren() {

        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());

        drawChart();
    }
}
