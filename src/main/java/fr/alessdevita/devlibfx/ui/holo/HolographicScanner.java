package fr.alessdevita.devlibfx.ui.holo;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/**
 * Container that projects a moving "scanner" grid on top of its content.
 * Put your UI inside this pane to get a holographic scanning feel.
 */
public class HolographicScanner extends StackPane {

    private final Canvas overlay = new Canvas();
    private final AnimationTimer timer;

    private Color gridColor = Color.rgb(80, 210, 255);
    private double gridAlpha = 0.08;
    private double beamAlpha = 0.22;
    private double gridSpacing = 22.0;
    private double beamHeight = 90.0;
    private double beamSpeed = 140.0; // px/sec

    private long lastNanos = 0L;
    private double beamY = 0.0;

    public HolographicScanner() {
        overlay.setMouseTransparent(true);
        getChildren().add(overlay);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutOverlay();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    redraw();
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;

                beamY += beamSpeed * dt;
                double h = overlay.getHeight();
                if (h > 0 && beamY > h + beamHeight) {
                    beamY = -beamHeight;
                }
                redraw();
            }
        };
        timer.start();
    }

    private void layoutOverlay() {
        overlay.setWidth(getWidth());
        overlay.setHeight(getHeight());
        redraw();
    }

    private void redraw() {
        double w = overlay.getWidth();
        double h = overlay.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = overlay.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        g.setGlobalBlendMode(BlendMode.SCREEN);

        // grid
        g.setStroke(Color.color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), gridAlpha));
        g.setLineWidth(1.0);
        for (double x = 0; x <= w; x += gridSpacing) g.strokeLine(x, 0, x, h);
        for (double y = 0; y <= h; y += gridSpacing) g.strokeLine(0, y, w, y);

        // beam (soft gradient via stacked rects)
        double top = beamY;
        double bottom = beamY + beamHeight;
        for (int i = 0; i < 14; i++) {
            double t = i / 13.0;
            double yy = top + (bottom - top) * t;
            double a = beamAlpha * (1.0 - Math.abs(t - 0.5) * 2.0);
            g.setFill(Color.color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), Math.max(0.0, a)));
            g.fillRect(0, yy, w, beamHeight / 14.0);
        }

        g.setGlobalBlendMode(BlendMode.SRC_OVER);
    }

    public void setGridColor(Color gridColor) {
        this.gridColor = gridColor == null ? Color.rgb(80, 210, 255) : gridColor;
        redraw();
    }

    public void setGridAlpha(double gridAlpha) {
        this.gridAlpha = Math.max(0.0, Math.min(1.0, gridAlpha));
        redraw();
    }

    public void setBeamAlpha(double beamAlpha) {
        this.beamAlpha = Math.max(0.0, Math.min(1.0, beamAlpha));
        redraw();
    }

    public void setGridSpacing(double gridSpacing) {
        this.gridSpacing = Math.max(6.0, gridSpacing);
        redraw();
    }

    public void setBeamHeight(double beamHeight) {
        this.beamHeight = Math.max(10.0, beamHeight);
        redraw();
    }

    public void setBeamSpeed(double beamSpeed) {
        this.beamSpeed = beamSpeed;
    }
}

