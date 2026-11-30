
package com.smartlostfound.util;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;

public class KeyboardNavigation {

    public static void enable(Pane root, List<Node> controls) {

        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

            Node focusedNode = root.getScene() == null
                    ? null
                    : root.getScene().getFocusOwner();

            List<Node> navigableControls = new ArrayList<>();

            if (controls != null) {
                for (Node control : controls) {
                    addIfFocusable(control, navigableControls);
                }
            }

            collectFocusableControls(root, navigableControls);

            if (navigableControls.isEmpty()) {
                return;
            }

            // UP and DOWN navigation
            if (event.getCode() == KeyCode.DOWN ||
                event.getCode() == KeyCode.UP) {

                // Let an open dropdown handle its own navigation.
                if (focusedNode instanceof ComboBoxBase<?> combo
                        && combo.isShowing()) {
                    return;
                }

                // Allow normal cursor movement inside TextArea.
                if (focusedNode instanceof TextArea area) {

                    String text = area.getText();
                    int caret = area.getCaretPosition();

                    boolean firstLine =
                            !text.substring(0, caret).contains("\n");

                    boolean lastLine =
                            !text.substring(caret).contains("\n");

                    if (event.getCode() == KeyCode.DOWN && !lastLine) {
                        return;
                    }

                    if (event.getCode() == KeyCode.UP && !firstLine) {
                        return;
                    }
                }

                int currentIndex =
                        navigableControls.indexOf(focusedNode);

                int direction =
                        event.getCode() == KeyCode.DOWN ? 1 : -1;

                int nextIndex = currentIndex;

                for (int i = 0; i < navigableControls.size(); i++) {

                    nextIndex += direction;

                    if (nextIndex >= navigableControls.size()) {
                        nextIndex = 0;
                    }

                    if (nextIndex < 0) {
                        nextIndex = navigableControls.size() - 1;
                    }

                    Node nextControl =
                            navigableControls.get(nextIndex);

                    if (nextControl.isVisible()
                            && nextControl.isManaged()
                            && !nextControl.isDisabled()) {

                        nextControl.requestFocus();
                        event.consume();
                        break;
                    }
                }
            }

            // ENTER opens ComboBoxes and DatePickers.
            else if (event.getCode() == KeyCode.ENTER
                    && focusedNode instanceof ComboBoxBase<?> combo
                    && !combo.isDisabled()) {

                if (!combo.isShowing()) {
                    combo.show();
                    event.consume();
                }
            }

            // ENTER activates buttons and radio buttons.
            else if (event.getCode() == KeyCode.ENTER
                    && focusedNode instanceof ButtonBase button
                    && !button.isDisabled()) {

                button.fire();
                event.consume();
            }
        });
    }

    private static void collectFocusableControls(
            Node node,
            List<Node> controls) {

        if (node instanceof ScrollPane scrollPane) {
            if (scrollPane.getContent() != null) {
                collectFocusableControls(
                        scrollPane.getContent(),
                        controls
                );
            }
        }

        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collectFocusableControls(child, controls);
            }
        }

        addIfFocusable(node, controls);
    }

    private static void addIfFocusable(
            Node node,
            List<Node> controls) {

        if (node instanceof Control
                && node.isFocusTraversable()
                && node.isVisible()
                && node.isManaged()
                && !node.isDisabled()
                && !controls.contains(node)) {

            controls.add(node);
        }
    }
}
