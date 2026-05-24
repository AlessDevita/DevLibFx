package fr.alessdevita.devlibfx.tests;

import fr.alessdevita.devlibfx.sbc.bridge.SystemBridgeController;
import fr.alessdevita.devlibfx.sbc.bridge.adapters.SystemAdapter;
import fr.alessdevita.devlibfx.sbc.bridge.model.CommandSpec;
import fr.alessdevita.devlibfx.sbc.ui.GlassOverlayPanel;
import fr.alessdevita.devlibfx.sbc.ui.TransparentOverlayStage;
import fr.alessdevita.devlibfx.sbc.ui.notifications.HudNotification;
import fr.alessdevita.devlibfx.sbc.ui.notifications.HudNotificationCenter;
import fr.alessdevita.devlibfx.sbc.ui.safety.CriticalActionGuard;
import fr.alessdevita.devlibfx.sbc.ui.terminal.CommandTerminalView;
import fr.alessdevita.devlibfx.sbc.ui.widgets.ProcessManagerWidget;
import fr.alessdevita.devlibfx.sbc.ui.widgets.ResourceMonitorWidget;
import fr.alessdevita.devlibfx.ui.ai.DiagnosticLogPanel;
import fr.alessdevita.devlibfx.ui.control.NodeConnectionCanvas;
import fr.alessdevita.devlibfx.ui.holo.ScanlineOverlay;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * SBC demo: overlay panel + terminal + resource monitor + process manager + safety guard.
 */
public class SbcDemoApp extends Application {
    @Override
    public void start(Stage stage) {
        SystemAdapter system = SystemBridgeController.detectAdapter();

        CriticalActionGuard guard = new CriticalActionGuard();
        CommandTerminalView terminal = new CommandTerminalView();
        DiagnosticLogPanel diag = new DiagnosticLogPanel();
        ResourceMonitorWidget monitor = new ResourceMonitorWidget(system);
        ProcessManagerWidget processes = new ProcessManagerWidget(system, guard);
        HudNotificationCenter hud = new HudNotificationCenter();
        NodeConnectionCanvas links = new NodeConnectionCanvas();

        Button run = new Button("Run Command");
        Button runCritical = new Button("Run Critical");
        run.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(120,235,255,0.35); -fx-border-radius: 6; -fx-background-radius: 6;");
        runCritical.setStyle("-fx-background-color: rgba(255,185,80,0.18); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(255,185,80,0.55); -fx-border-radius: 6; -fx-background-radius: 6;");

        run.setOnAction(e -> {
            // Safe default command per OS
            List<String> cmd = safeDefaultCommand();
            runWithSafety(system, guard, terminal, diag, hud, cmd, false);
        });

        runCritical.setOnAction(e -> {
            List<String> cmd = criticalDemoCommand();
            runWithSafety(system, guard, terminal, diag, hud, cmd, true);
        });

        HBox top = new HBox(10, run, runCritical);
        top.setPadding(new Insets(8));
        top.setAlignment(Pos.CENTER_LEFT);

        SplitPane center = new SplitPane();
        center.setOrientation(javafx.geometry.Orientation.VERTICAL);
        center.getItems().addAll(terminal, diag);
        center.setDividerPositions(0.62);

        BorderPane layout = new BorderPane();
        layout.setTop(top);
        layout.setCenter(center);
        layout.setRight(monitor);
        layout.setBottom(processes);
        BorderPane.setMargin(monitor, new Insets(8));
        BorderPane.setMargin(processes, new Insets(8));
        BorderPane.setMargin(center, new Insets(8));

        GlassOverlayPanel glass = new GlassOverlayPanel();
        glass.getChildren().add(layout);

        StackPane root = new StackPane(glass);
        root.setStyle("-fx-background-color: rgba(0,0,0,0.0);");

        // Full-screen connection canvas overlay
        root.getChildren().add(links);
        links.prefWidthProperty().bind(root.widthProperty());
        links.prefHeightProperty().bind(root.heightProperty());
        // Connect important widgets (visual data flow)
        links.connect(terminal, monitor);
        links.connect(monitor, processes);

        ScanlineOverlay scan = new ScanlineOverlay();
        scan.setAlpha(0.12);
        root.getChildren().add(scan);

        root.getChildren().add(hud);
        root.getChildren().add(guard);

        Scene scene = new Scene(root, 1180, 760);
        TransparentOverlayStage.configure(stage, scene);
        stage.setTitle("DevLibFX - SBC Demo");
        stage.setScene(scene);
        stage.show();

        hud.push(new HudNotification("SBC", "Overlay ready", Color.rgb(160, 245, 200, 0.9)));
    }

    private static List<String> safeDefaultCommand() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) return List.of("cmd", "/c", "echo", "SBC OK");
        return List.of("sh", "-lc", "echo SBC OK");
    }

    private static List<String> criticalDemoCommand() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) return List.of("cmd", "/c", "dir");
        return List.of("sh", "-lc", "ls -la");
    }

    private static void runWithSafety(SystemAdapter system,
                                      CriticalActionGuard guard,
                                      CommandTerminalView terminal,
                                      DiagnosticLogPanel diag,
                                      HudNotificationCenter hud,
                                      List<String> cmd,
                                      boolean forceCritical) {
        boolean critical = forceCritical || looksCritical(cmd);
        Runnable run = () -> {
            terminal.appendCommand(cmd);
            try {
                var handle = system.executeCommand(new CommandSpec(cmd, null, Map.of(), Duration.ofSeconds(10)));
                terminal.connect(handle);
                handle.addListener((type, line) -> {
                    var level = switch (type) {
                        case STDOUT -> fr.alessdevita.devlibfx.ui.system.SystemLogStream.Level.NORMAL;
                        case STDERR -> fr.alessdevita.devlibfx.ui.system.SystemLogStream.Level.CRITICAL;
                    };
                    diag.append(level, line);
                });
                hud.push(new HudNotification("SBC", "Command started (pid " + handle.getPid() + ")", Color.rgb(110, 230, 255, 0.9)));
            } catch (Exception ex) {
                terminal.appendInfo("error: " + ex.getMessage());
                diag.append(fr.alessdevita.devlibfx.ui.system.SystemLogStream.Level.CRITICAL, "error: " + ex.getMessage());
                hud.push(new HudNotification("SBC", "Command error: " + ex.getMessage(), Color.rgb(255, 95, 95, 0.9)));
            }
        };

        if (!critical) {
            run.run();
            return;
        }

        guard.confirm("Authorize command execution?\n" + String.join(" ", cmd), 3, run);
    }

    private static boolean looksCritical(List<String> cmd) {
        if (cmd == null) return false;
        String s = String.join(" ", cmd).toLowerCase();
        return s.contains("rm ") ||
                s.contains("del ") ||
                s.contains("shutdown") ||
                s.contains("reboot") ||
                s.contains("format") ||
                s.contains("diskpart") ||
                s.contains("reg ") ||
                s.contains("taskkill") ||
                s.contains("kill ") ||
                s.contains("stop-process");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
