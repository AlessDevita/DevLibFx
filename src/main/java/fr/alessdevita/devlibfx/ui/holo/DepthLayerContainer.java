package fr.alessdevita.devlibfx.ui.holo;

import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Simple "fake depth" container:
 * attach nodes to layers with a depth in [0..1].
 * 0 = foreground (sharp), 1 = background (blurry).
 */
public class DepthLayerContainer extends Pane {

    public static class Layer {
        private final Node node;
        private final double depth;

        private Layer(Node node, double depth) {
            this.node = node;
            this.depth = depth;
        }

        public Node getNode() { return node; }
        public double getDepth() { return depth; }
    }

    private final List<Layer> layers = new ArrayList<>();
    private double maxBlurRadius = 14.0;

    public DepthLayerContainer() {
        setPickOnBounds(false);
    }

    public Layer addLayer(Node node, double depth01) {
        Objects.requireNonNull(node, "node");
        double d = clamp01(depth01);
        GaussianBlur blur = new GaussianBlur(d * maxBlurRadius);
        node.setEffect(blur);
        getChildren().add(node);
        Layer layer = new Layer(node, d);
        layers.add(layer);
        return layer;
    }

    public void setMaxBlurRadius(double maxBlurRadius) {
        this.maxBlurRadius = Math.max(0.0, maxBlurRadius);
        // Re-apply
        for (Layer l : layers) {
            if (l.node.getEffect() instanceof GaussianBlur gb) {
                gb.setRadius(l.depth * this.maxBlurRadius);
            } else {
                l.node.setEffect(new GaussianBlur(l.depth * this.maxBlurRadius));
            }
        }
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

