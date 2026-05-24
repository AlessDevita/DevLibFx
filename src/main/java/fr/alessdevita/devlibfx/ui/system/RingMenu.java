package fr.alessdevita.devlibfx.ui.system;

import javafx.animation.FadeTransition;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Circular contextual menu (cinematic quick-select vibe).
 * This is an overlay Node you add to a root Pane/StackPane and call installOn(sceneRoot).
 */
public class RingMenu extends Pane {

    public static class Item {
        private final String label;
        private final Runnable action;

        public Item(String label, Runnable action) {
            this.label = Objects.requireNonNull(label, "label");
            this.action = Objects.requireNonNull(action, "action");
        }

        public String getLabel() { return label; }
        public Runnable getAction() { return action; }
    }

    private final List<Item> items = new ArrayList<>();
    private final List<StackPane> buttons = new ArrayList<>();

    private double radius = 90.0;
    private double buttonRadius = 22.0;

    public RingMenu() {
        setMouseTransparent(false);
        setVisible(false);
        setPickOnBounds(false);
        setManaged(false);

        // click outside closes
        addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) hide();
        });
    }

    public void setItems(List<Item> items) {
        this.items.clear();
        this.buttons.clear();
        getChildren().clear();
        if (items != null) this.items.addAll(items);
        buildButtons();
    }

    private void buildButtons() {
        for (Item it : items) {
            StackPane b = makeButton(it);
            buttons.add(b);
            getChildren().add(b);
        }
    }

    private StackPane makeButton(Item it) {
        Circle c = new Circle(buttonRadius);
        c.setFill(Color.rgb(20, 40, 55, 0.65));
        c.setStroke(Color.rgb(120, 235, 255, 0.8));
        c.setStrokeWidth(1.5);

        Text t = new Text(it.getLabel());
        t.setFill(Color.rgb(190, 250, 255, 0.9));
        t.setFont(Font.font("Segoe UI", 10));

        StackPane p = new StackPane(c, t);
        p.setOnMouseEntered(e -> c.setFill(Color.rgb(30, 70, 90, 0.75)));
        p.setOnMouseExited(e -> c.setFill(Color.rgb(20, 40, 55, 0.65)));
        p.setOnMouseClicked(e -> {
            e.consume();
            hide();
            it.getAction().run();
        });
        return p;
    }

    public void showAt(Point2D scenePoint) {
        if (scenePoint == null) return;
        if (getParent() == null) return;
        setVisible(true);
        setOpacity(0.0);

        // Place at scene point in parent's coords
        Point2D local = getParent().sceneToLocal(scenePoint);
        relocate(local.getX(), local.getY());

        layoutButtons();

        FadeTransition ft = new FadeTransition(Duration.millis(120), this);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    public void hide() {
        if (!isVisible()) return;
        FadeTransition ft = new FadeTransition(Duration.millis(100), this);
        ft.setFromValue(getOpacity());
        ft.setToValue(0.0);
        ft.setOnFinished(e -> setVisible(false));
        ft.play();
    }

    private void layoutButtons() {
        int n = buttons.size();
        if (n == 0) return;
        double cx = 0.0;
        double cy = 0.0;
        for (int i = 0; i < n; i++) {
            double a = (Math.PI * 2.0) * (i / (double) n) - Math.PI / 2.0;
            double x = cx + Math.cos(a) * radius;
            double y = cy + Math.sin(a) * radius;
            StackPane b = buttons.get(i);
            b.relocate(x - buttonRadius, y - buttonRadius);
        }
    }

    /**
     * Installs right-click hook on a node to open this menu.
     */
    public void installOn(Node node) {
        Objects.requireNonNull(node, "node");
        node.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                e.consume();
                showAt(new Point2D(e.getSceneX(), e.getSceneY()));
            } else if (isVisible()) {
                hide();
            }
        });
    }

    public void setRadius(double radius) {
        this.radius = Math.max(10.0, radius);
        if (isVisible()) layoutButtons();
    }

    public void setButtonRadius(double buttonRadius) {
        this.buttonRadius = Math.max(8.0, buttonRadius);
        // rebuild visuals for correct circle size
        setItems(List.copyOf(items));
    }
}
