package fr.alessdevita.devlibfx.sbc.ui.widgets;

import fr.alessdevita.devlibfx.sbc.bridge.SystemInterface;
import fr.alessdevita.devlibfx.sbc.bridge.model.SystemLoad;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.File;
import java.nio.file.FileStore;
import java.nio.file.Files;

/**
 * Simple resource gauges (CPU + RAM) using SystemInterface.getSystemLoad().
 */
public class ResourceMonitorWidget extends VBox {

    private final ProgressBar cpu = new ProgressBar(0);
    private final Label cpuLabel = new Label("CPU: -");
    private final ProgressBar ram = new ProgressBar(0);
    private final Label ramLabel = new Label("RAM: -");
    private final ProgressBar disk = new ProgressBar(0);
    private final Label diskLabel = new Label("Disk: -");
    private final ProgressBar net = new ProgressBar(ProgressBar.INDETERMINATE_PROGRESS);
    private final Label netLabel = new Label("Net: n/a");

    private final AnimationTimer timer;
    private long lastNanos = 0L;
    private double acc = 0.0;

    // Optional override: callers can feed a network load ratio [0..1].
    // If null, we show throughput when available (in/out Bps from SystemLoad).
    private Double networkLoad = null;

    public ResourceMonitorWidget(SystemInterface system) {
        setSpacing(8);
        setPadding(new Insets(8));
        setStyle("-fx-background-color: rgba(10,20,26,0.55); -fx-border-color: rgba(120,235,255,0.25);");

        for (Label l : new Label[]{cpuLabel, ramLabel, diskLabel, netLabel}) {
            l.setTextFill(Color.rgb(200, 250, 255, 0.92));
            l.setFont(Font.font("Consolas", 12));
        }

        styleBar(cpu);
        styleBar(ram);
        styleBar(disk);
        styleBar(net);

        HBox cpuRow = new HBox(10, cpuLabel, cpu);
        cpuRow.setAlignment(Pos.CENTER_LEFT);
        HBox ramRow = new HBox(10, ramLabel, ram);
        ramRow.setAlignment(Pos.CENTER_LEFT);
        HBox diskRow = new HBox(10, diskLabel, disk);
        diskRow.setAlignment(Pos.CENTER_LEFT);
        HBox netRow = new HBox(10, netLabel, net);
        netRow.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(cpuRow, ramRow, diskRow, netRow);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) { lastNanos = now; return; }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                acc += dt;
                if (acc < 0.5) return;
                acc = 0.0;
                update(system.getSystemLoad());
            }
        };
        timer.start();
    }

    private void update(SystemLoad load) {
        if (load == null) return;

        double cpuLoad = load.getCpuLoad();
        if (cpuLoad >= 0) {
            cpu.setProgress(clamp01(cpuLoad));
            cpuLabel.setText(String.format("CPU: %d%%", (int) Math.round(cpuLoad * 100)));
        } else {
            cpu.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            cpuLabel.setText("CPU: n/a");
        }

        long total = load.getTotalMemoryBytes();
        long used = load.getUsedMemoryBytes();
        if (total > 0 && used >= 0) {
            double p = used / (double) total;
            ram.setProgress(clamp01(p));
            ramLabel.setText(String.format("RAM: %d%%", (int) Math.round(p * 100)));
        } else {
            ram.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            ramLabel.setText("RAM: n/a");
        }

        // Disk usage: best-effort for default root.
        double diskRatio = diskUsageRatio();
        if (diskRatio >= 0) {
            disk.setProgress(clamp01(diskRatio));
            diskLabel.setText(String.format("Disk: %d%%", (int) Math.round(diskRatio * 100)));
        } else {
            disk.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            diskLabel.setText("Disk: n/a");
        }

        if (networkLoad != null) {
            double n = clamp01(networkLoad);
            net.setProgress(n);
            netLabel.setText(String.format("Net: %d%%", (int) Math.round(n * 100)));
            return;
        }

        long in = load.getNetworkInBps();
        long out = load.getNetworkOutBps();
        if (in >= 0 && out >= 0) {
            netLabel.setText("Net: in " + humanBps(in) + " / out " + humanBps(out));
            // map to a rough scale (1 MB/s => full)
            double combined = (in + out) / 1_000_000.0;
            net.setProgress(clamp01(combined));
        } else {
            net.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            netLabel.setText("Net: n/a");
        }
    }

    private void styleBar(ProgressBar bar) {
        bar.setPrefWidth(180);
        bar.setStyle("-fx-accent: rgba(110,230,255,0.85);");
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }

    private static double diskUsageRatio() {
        try {
            File[] roots = File.listRoots();
            if (roots == null || roots.length == 0) return -1;
            File root = roots[0];
            FileStore store = Files.getFileStore(root.toPath());
            long total = store.getTotalSpace();
            long usable = store.getUsableSpace();
            if (total <= 0) return -1;
            long used = total - usable;
            return used / (double) total;
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Optional external feed for network load ratio [0..1] (e.g., from an OS-specific provider).
     */
    public void setNetworkLoad(Double networkLoad01) {
        this.networkLoad = networkLoad01;
    }

    private static String humanBps(long bps) {
        if (bps < 1000) return bps + " B/s";
        double kb = bps / 1000.0;
        if (kb < 1000) return String.format("%.0f KB/s", kb);
        double mb = kb / 1000.0;
        if (mb < 1000) return String.format("%.1f MB/s", mb);
        double gb = mb / 1000.0;
        return String.format("%.2f GB/s", gb);
    }
}
