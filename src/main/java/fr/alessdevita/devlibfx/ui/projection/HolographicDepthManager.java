package fr.alessdevita.devlibfx.ui.projection;

import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Simple 3D-ish layer manager using TranslateZ + blur.
 * Near objects: z closer to 0, sharper. Far objects: more negative z, blurrier.
 *
 * Note: JavaFX's 3D pipeline is limited; this is mostly a "projection" illusion helper.
 */
public class HolographicDepthManager extends Pane {

    public static class DepthLayer {
        private final Node node;
        private final double z;

        private DepthLayer(Node node, double z) {
            this.node = node;
            this.z = z;
        }

        public Node getNode() { return node; }
        public double getZ() { return z; }
    }

    private final List<DepthLayer> layers = new ArrayList<>();
    private double maxBlurRadius = 18.0;
    private double farZ = -600.0;

    public HolographicDepthManager() {
        setPickOnBounds(false);
        setDepthTest(javafx.scene.DepthTest.ENABLE);
    }

    /**
     * Adds a node at a given Z. Use values in [-farZ..0] (e.g. -400 is far, 0 is near).
     */
    public DepthLayer add(Node node, double z) {
        Objects.requireNonNull(node, "node");
        node.setTranslateZ(z);
        node.setEffect(new GaussianBlur(blurForZ(z)));
        getChildren().add(node);
        DepthLayer l = new DepthLayer(node, z);
        layers.add(l);
        sortByZ();
        return l;
    }

    private void sortByZ() {
        // far back first (more negative), near last
        layers.sort(Comparator.comparingDouble(DepthLayer::getZ));
        getChildren().setAll(layers.stream().map(DepthLayer::getNode).toList());
    }

    private double blurForZ(double z) {
        double t = 0.0;
        if (farZ != 0.0) {
            t = clamp01((-z) / (-farZ)); // z is negative
        }
        return t * maxBlurRadius;
    }

    public void setMaxBlurRadius(double maxBlurRadius) {
        this.maxBlurRadius = Math.max(0.0, maxBlurRadius);
        for (DepthLayer l : layers) {
            l.node.setEffect(new GaussianBlur(blurForZ(l.z)));
        }
    }

    public void setFarZ(double farZ) {
        this.farZ = Math.min(-1.0, farZ);
        for (DepthLayer l : layers) {
            l.node.setEffect(new GaussianBlur(blurForZ(l.z)));
        }
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

