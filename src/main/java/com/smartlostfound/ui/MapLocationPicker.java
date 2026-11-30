
package com.smartlostfound.ui;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Worker;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

public class MapLocationPicker extends VBox {

    private final WebView webView;
    private final WebEngine webEngine;
    private final Label statusLabel;

    private Double latitude;
    private Double longitude;

    private final BooleanProperty selectionAvailable =
            new SimpleBooleanProperty(false);

    // Keep a strong reference to the JavaScript bridge.
    private final JavaBridge javaBridge = new JavaBridge();

    public MapLocationPicker(Double initialLatitude, Double initialLongitude) {

        setSpacing(10);
        setPrefSize(700, 500);

        webView = new WebView();
        webEngine = webView.getEngine();

        webView.setPrefSize(700, 450);
        webView.setMinHeight(350);

        statusLabel = new Label("Click the map to select a location.");
        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #245747;"
        );

        getChildren().addAll(webView, statusLabel);
        VBox.setVgrow(webView, Priority.ALWAYS);

        if (isValidCoordinates(initialLatitude, initialLongitude)) {
            latitude = initialLatitude;
            longitude = initialLongitude;
            selectionAvailable.set(true);

            statusLabel.setText(formatCoordinates());
        }

        webEngine.getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {

                    if (newState == Worker.State.SUCCEEDED) {
                        initializeMap();
                    }

                    if (newState == Worker.State.FAILED) {
                        statusLabel.setText(
                                "Unable to load the map. Check your internet connection."
                        );
                    }
                }
        );

        webEngine.loadContent(createMapHTML());
    }

    private void initializeMap() {

        try {
            JSObject window =
                    (JSObject) webEngine.executeScript("window");

            window.setMember("javaBridge", javaBridge);

            webEngine.executeScript("initializeMap();");

            if (latitude != null && longitude != null) {

                webEngine.executeScript(
                        "setInitialLocation(" +
                        latitude + "," + longitude +
                        ");"
                );
            }

        } catch (Exception e) {

            statusLabel.setText(
                    "The map could not be initialized: " + e.getMessage()
            );
        }
    }

    private String createMapHTML() {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">

                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">

                    <link
                        rel="stylesheet"
                        href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
                    />

                    <script
                        src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js">
                    </script>

                    <style>
                        html, body {
                            width: 100%;
                            height: 100%;
                            margin: 0;
                            padding: 0;
                            overflow: hidden;
                            font-family: Arial, sans-serif;
                        }

                        #map {
                            width: 100%;
                            height: 100%;
                            min-height: 400px;
                            background: #E8E8E8;
                        }

                        #map-error {
                            display: none;
                            padding: 20px;
                            color: #8B3030;
                            font-size: 14px;
                        }
                    </style>
                </head>

                <body>

                    <div id="map-error">
                        The map library could not be loaded.
                        Please check your internet connection.
                    </div>

                    <div id="map"></div>

                    <script>

                        let map;
                        let marker;

                        function initializeMap() {

                            if (typeof L === "undefined") {

                                document.getElementById("map").style.display = "none";
                                document.getElementById("map-error").style.display = "block";

                                return;
                            }

                            // JavaFX WebView can have problems rendering Leaflet's
                            // hardware-accelerated 3D tile transforms.
                            L.Browser.any3d = false;

                            map = L.map("map", {
                                zoomControl: true,
                                scrollWheelZoom: true,

                                zoomAnimation: false,
                                fadeAnimation: false,
                                markerZoomAnimation: false,

                                preferCanvas: true
                            }).setView(
                                [33.865458, 35.985047],
                                16
                            );

                            const tileLayer = L.tileLayer(
                                "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
                                {
                                    maxZoom: 19,
                                    attribution:
                                        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'
                                }
                            );

                            tileLayer.addTo(map);

                            tileLayer.on("tileerror", function(event) {
                                console.warn("Esri tile failed to load:", event.tile.src);
                            });

                            map.on("click", function(event) {
                                placeMarker(event.latlng);
                            });

                            // Refresh the map after WebView layout is complete.
                            // Observe changes in the actual map container size.
                            const mapContainer = document.getElementById("map");

                            const resizeObserver = new ResizeObserver(function() {
                                map.invalidateSize({
                                    animate: false,
                                    pan: false
                                });
                            });

                            resizeObserver.observe(mapContainer);

                            // Initial refresh after the WebView has completed layout.
                            requestAnimationFrame(function() {
                                map.invalidateSize({
                                    animate: false,
                                    pan: false
                                });
                            });

                            setTimeout(function() {
                                map.invalidateSize({
                                    animate: false,
                                    pan: false
                                });
                            }, 500);
                        }

                        function placeMarker(latlng) {

                            if (!marker) {

                                marker = L.marker(latlng, {
                                    draggable: true
                                }).addTo(map);

                                marker.on("dragend", function() {
                                    updateSelectedLocation(marker.getLatLng());
                                });

                            } else {

                                marker.setLatLng(latlng);
                            }

                            updateSelectedLocation(latlng);
                        }

                        function updateSelectedLocation(latlng) {

                            const lat = latlng.lat;
                            const lng = latlng.lng;

                            if (window.javaBridge) {
                                window.javaBridge.locationSelected(lat, lng);
                            }
                        }

                        function setInitialLocation(lat, lng) {

                            if (!map) {
                                return;
                            }

                            const location = L.latLng(lat, lng);

                            map.setView(location, 16);
                            placeMarker(location);

                            setTimeout(function() {
                                map.invalidateSize(true);
                            }, 300);
                        }

                    </script>

                </body>
                </html>
                """;
    }

    private boolean isValidCoordinates(Double lat, Double lng) {

        return lat != null &&
               lng != null &&
               Double.isFinite(lat) &&
               Double.isFinite(lng) &&
               lat >= -90 && lat <= 90 &&
               lng >= -180 && lng <= 180;
    }

    private String formatCoordinates() {

        return String.format(
                java.util.Locale.US,
                "Selected location: %.6f, %.6f",
                latitude,
                longitude
        );
    }

    public boolean hasSelection() {
        return isValidCoordinates(latitude, longitude);
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public BooleanProperty selectionAvailableProperty() {
        return selectionAvailable;
    }

    public class JavaBridge {

        public void locationSelected(double lat, double lng) {

            if (!isValidCoordinates(lat, lng)) {
                return;
            }

            Platform.runLater(() -> {

                latitude = lat;
                longitude = lng;

                selectionAvailable.set(true);

                statusLabel.setText(formatCoordinates());
            });
        }
    }
}
