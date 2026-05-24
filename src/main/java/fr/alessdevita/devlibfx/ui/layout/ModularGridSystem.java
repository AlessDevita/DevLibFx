package fr.alessdevita.devlibfx.ui.layout;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Dashboard-like layout pane with an invisible snap grid + simple drag-to-reposition.
 * This is intentionally lightweight: no persistence, no resizing handles.
 */
public class ModularGridSystem extends Pane {

    private double grid = 16.0;
    private boolean snap = true;

    private final Map<Node, DragState> dragStates = new IdentityHashMap<>();

    private static class DragState {
        Point2D pressScene;
        double startX;
        double startY;
    }

    public ModularGridSystem() {
        setPickOnBounds(true);
        setStyle("-fx-background-color: rgba(0,0,0,0.0);");
    }

    public void addWidget(Node node, double x, double y) {
        Objects.requireNonNull(node, "node");
        getChildren().add(node);
        node.relocate(snap ? snap(x) : x, snap ? snap(y) : y);
        enableDrag(node);
    }

    public void enableDrag(Node node) {
        Objects.requireNonNull(node, "node");
        DragState st = dragStates.computeIfAbsent(node, n -> new DragState());

        node.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            st.pressScene = new Point2D(e.getSceneX(), e.getSceneY());
            st.startX = node.getLayoutX();
            st.startY = node.getLayoutY();
            node.toFront();
        });

        node.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            if (st.pressScene == null) return;
            double dx = e.getSceneX() - st.pressScene.getX();
            double dy = e.getSceneY() - st.pressScene.getY();
            node.relocate(st.startX + dx, st.startY + dy);
        });

        node.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (st.pressScene == null) return;
            st.pressScene = null;
            if (!snap) return;
            node.relocate(snap(node.getLayoutX()), snap(node.getLayoutY()));
        });
    }

    public void setGrid(double grid) {
        this.grid = Math.max(4.0, grid);
    }

    public void setSnap(boolean snap) {
        this.snap = snap;
    }

    private double snap(double v) {
        return Math.round(v / grid) * grid;
    }
}

