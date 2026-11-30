
package com.smartlostfound.ui;

import javafx.concurrent.Worker;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class MapLocationView extends VBox {

    private final WebView webView;
    private final WebEngine webEngine;

    public MapLocationView(double latitude, double longitude) {

        setPrefSize(700, 320);
        setMinHeight(280);

        webView = new WebView();
        webEngine = webView.getEngine();

        webView.setPrefSize(700, 320);
        webView.setMinHeight(280);

        getChildren().add(webView);
        VBox.setVgrow(webView, Priority.ALWAYS);

        webEngine.getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {

                    if (newState == Worker.State.SUCCEEDED) {
                        initializeMap(latitude, longitude);
                    }
                }
        );

        webEngine.loadContent(createMapHTML());
    }

    private void initializeMap(double latitude, double longitude) {

        try {
            webEngine.executeScript("initializeMap("
                    + latitude + "," + longitude + ");");

        } catch (Exception e) {
            System.err.println(
                    "Could not initialize item location map: "
                    + e.getMessage()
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
                        }

                        #map {
                            width: 100%;
                            height: 100%;
                            min-height: 280px;
                            background: #E8E8E8;
                        }
                    </style>
                </head>

                <body>

                    <div id="map"></div>

                    <script>

                        function initializeMap(latitude, longitude) {

                            if (typeof L === "undefined") {
                                document.getElementById("map").innerHTML =
                                    "Map unavailable. Check your internet connection.";
                                return;
                            }

                            // Compatibility fix for JavaFX WebView.
                            L.Browser.any3d = false;

                            const map = L.map("map", {
                                zoomControl: true,
                                scrollWheelZoom: false,
                                zoomAnimation: false,
                                fadeAnimation: false,
                                markerZoomAnimation: false,
                                preferCanvas: true
                            }).setView(
                                [latitude, longitude],
                                16
                            );

                            L.tileLayer(
                                "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
                                {
                                    maxZoom: 19,
                                    attribution:
                                        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'
                                }
                            ).addTo(map);

                            // Show the saved approximate location.
                            L.marker([latitude, longitude])
                                .addTo(map)
                                .bindPopup("Reported item location");

                            // Correct WebView layout sizing.
                            setTimeout(function() {
                                map.invalidateSize(true);
                            }, 300);

                            setTimeout(function() {
                                map.invalidateSize(true);
                            }, 800);
                        }

                    </script>

                </body>
                </html>
                """;
    }
}
