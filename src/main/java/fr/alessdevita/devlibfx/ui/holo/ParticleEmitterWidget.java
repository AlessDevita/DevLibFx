package fr.alessdevita.devlibfx.ui.holo;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Small overlay that emits floating particles around a target Node.
 * Typical usage: put it in the same StackPane as the button and setTarget(button).
 */
public class ParticleEmitterWidget extends Region {

    private static class Particle {
        double x, y;
        double vx, vy;
        double life, maxLife;
        double size;
    }

    private final Canvas canvas = new Canvas();
    private final List<Particle> particles = new ArrayList<>();
    private final AnimationTimer timer;

    private Node target;
    private Color color = Color.rgb(110, 230, 255);
    private double spawnRate = 22.0; // particles/sec
    private double maxParticles = 120;
    private double radiusPad = 10.0;
    private double alpha = 0.35;

    private long lastNanos = 0L;
    private double spawnAcc = 0.0;

    public ParticleEmitterWidget() {
        getChildren().add(canvas);
        setMouseTransparent(true);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isVisible()) return;
                if (lastNanos == 0L) {
                    lastNanos = now;
                    redraw();
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                tick(dt);
                redraw();
            }
        };
        timer.start();
    }

    private void layoutCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    public void setTarget(Node target) {
        this.target = target;
    }

    private void tick(double dt) {
        if (target == null || getScene() == null) return;

        // Keep this overlay aligned with target bounds in scene coords.
        Bounds b = target.localToScene(target.getBoundsInLocal());
        Bounds s = sceneToLocal(b);
        double pad = radiusPad;
        relocate(s.getMinX() - pad, s.getMinY() - pad);
        setPrefSize(s.getWidth() + pad * 2, s.getHeight() + pad * 2);

        spawnAcc += dt * spawnRate;
        int toSpawn = (int) spawnAcc;
        spawnAcc -= toSpawn;

        if (particles.size() < maxParticles) {
            for (int i = 0; i < toSpawn; i++) spawnOne();
        }

        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.life += dt;
            if (p.life >= p.maxLife) {
                particles.remove(i);
                continue;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy -= 8.0 * dt; // gentle upward drift
        }
    }

    private void spawnOne() {
        double w = Math.max(1.0, getWidth());
        double h = Math.max(1.0, getHeight());
        ThreadLocalRandom r = ThreadLocalRandom.current();

        Particle p = new Particle();
        // spawn around the edges
        int edge = r.nextInt(4);
        p.x = switch (edge) {
            case 0 -> 0.0;
            case 1 -> w;
            case 2 -> r.nextDouble(0, w);
            default -> r.nextDouble(0, w);
        };
        p.y = switch (edge) {
            case 0 -> r.nextDouble(0, h);
            case 1 -> r.nextDouble(0, h);
            case 2 -> 0.0;
            default -> h;
        };

        p.vx = r.nextDouble(-22, 22);
        p.vy = r.nextDouble(-10, 18);
        p.life = 0.0;
        p.maxLife = r.nextDouble(1.2, 2.6);
        p.size = r.nextDouble(1.0, 2.8);
        particles.add(p);
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        for (Particle p : particles) {
            double t = 1.0 - (p.life / p.maxLife);
            double a = alpha * t;
            g.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), a));
            g.fillOval(p.x - p.size * 0.5, p.y - p.size * 0.5, p.size, p.size);
        }
    }

    public void setColor(Color color) {
        if (color != null) this.color = color;
    }

    public void setSpawnRate(double spawnRate) {
        this.spawnRate = Math.max(0.0, spawnRate);
    }

    public void setMaxParticles(double maxParticles) {
        this.maxParticles = Math.max(0.0, maxParticles);
        while (particles.size() > this.maxParticles) particles.remove(particles.size() - 1);
    }

    public void setRadiusPad(double radiusPad) {
        this.radiusPad = Math.max(0.0, radiusPad);
    }

    public void setAlpha(double alpha) {
        this.alpha = Math.max(0.0, Math.min(1.0, alpha));
    }
}

