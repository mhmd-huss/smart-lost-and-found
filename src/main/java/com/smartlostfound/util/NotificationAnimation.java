
package com.smartlostfound.util;

import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public final class NotificationAnimation {

    private NotificationAnimation() {
    }

    public static void playPulse(Node node) {

        if (node == null) {
            return;
        }

        ScaleTransition grow = new ScaleTransition(
                Duration.millis(140),
                node
        );

        grow.setToX(1.12);
        grow.setToY(1.12);
        grow.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition shrink = new ScaleTransition(
                Duration.millis(180),
                node
        );

        shrink.setToX(1.0);
        shrink.setToY(1.0);
        shrink.setInterpolator(Interpolator.EASE_BOTH);

        SequentialTransition animation =
                new SequentialTransition(grow, shrink);

        animation.play();
    }
}
