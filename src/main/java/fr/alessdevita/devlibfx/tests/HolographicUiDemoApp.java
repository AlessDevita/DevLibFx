package fr.alessdevita.devlibfx.tests;

import fr.alessdevita.devlibfx.ui.ai.InteractionGlow;
import fr.alessdevita.devlibfx.ui.ai.StatusStateController;
import fr.alessdevita.devlibfx.ui.ai.StatusBadge;
import fr.alessdevita.devlibfx.ui.ai.VoiceIndicator;
import fr.alessdevita.devlibfx.ui.ai.VoiceSynthesizerBubble;
import fr.alessdevita.devlibfx.ui.control.CommandHistorySidebar;
import fr.alessdevita.devlibfx.ui.control.DataStreamMonitor;
import fr.alessdevita.devlibfx.ui.debug.MemoryHeapMonitor;
import fr.alessdevita.devlibfx.ui.debug.HeapUsageIndicator;
import fr.alessdevita.devlibfx.ui.debug.ThreadStatusTicker;
import fr.alessdevita.devlibfx.ui.holo.HolographicScanner;
import fr.alessdevita.devlibfx.ui.holo.ParticleEmitterWidget;
import fr.alessdevita.devlibfx.ui.holo.ScanlineOverlay;
import fr.alessdevita.devlibfx.ui.projection.FlickerDecorator;
import fr.alessdevita.devlibfx.ui.projection.GlitchEffectContainer;
import fr.alessdevita.devlibfx.ui.projection.RadarScanWidget;
import fr.alessdevita.devlibfx.ui.system.ConnectionNode;
import fr.alessdevita.devlibfx.ui.system.RingMenu;
import fr.alessdevita.devlibfx.ui.system.SystemLogStream;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

/**
 * Demo screen assembling the "Jarvis-like" holographic widgets.
 * Run: Application.launch(HolographicUiDemoApp.class)
 */
public class HolographicUiDemoApp extends Application {

    @Override
    public void start(Stage stage) {
        SystemLogStream log = new SystemLogStream();
        log.setMaxLines(800);

        StatusBadge status = new StatusBadge("ONLINE");
        status.setGlowColor(Color.rgb(120, 235, 255, 0.65));

        ThreadStatusTicker ticker = new ThreadStatusTicker();
        MemoryHeapMonitor heap = new MemoryHeapMonitor();
        HeapUsageIndicator heapGauge = new HeapUsageIndicator();
        VoiceIndicator voice = new VoiceIndicator();
        DataStreamMonitor data = new DataStreamMonitor();
        RadarScanWidget radar = new RadarScanWidget();

        VoiceSynthesizerBubble bubble = new VoiceSynthesizerBubble();
        bubble.setText("Awaiting command...");
        bubble.setTyping(true);

        Button btnNormal = new Button("Log");
        Button btnWarn = new Button("Warn");
        Button btnCrit = new Button("Critical");
        Button btnTyping = new Button("Typing");

        for (Button b : List.of(btnNormal, btnWarn, btnCrit, btnTyping)) {
            b.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                    "-fx-border-color: rgba(120,235,255,0.45); -fx-border-radius: 6; -fx-background-radius: 6;");
            b.setMinHeight(30);
            InteractionGlow.install(b);
        }

        btnNormal.setOnAction(e -> log.append(SystemLogStream.Level.NORMAL, "Subsystem heartbeat OK"));
        btnWarn.setOnAction(e -> log.append(SystemLogStream.Level.WARNING, "Latency spike detected"));
        btnCrit.setOnAction(e -> log.append(SystemLogStream.Level.CRITICAL, "Critical: retry limit reached"));
        btnTyping.setOnAction(e -> bubble.setTyping(!bubble.isTyping()));

        HBox controls = new HBox(10, btnNormal, btnWarn, btnCrit, btnTyping);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox center = new VBox(10, bubble, controls);
        center.setAlignment(Pos.TOP_LEFT);
        center.setPadding(new Insets(12));
        VBox.setVgrow(bubble, Priority.NEVER);

        // feed monitors a bit when buttons are pressed
        btnNormal.setOnAction(e -> {
            log.append(SystemLogStream.Level.NORMAL, "Subsystem heartbeat OK");
            data.addIn(60);
            voice.setInputLevel(0.35);
            voice.setOutputLevel(0.20);
        });
        btnWarn.setOnAction(e -> {
            log.append(SystemLogStream.Level.WARNING, "Latency spike detected");
            data.addOut(120);
            voice.setInputLevel(0.55);
            voice.setOutputLevel(0.35);
        });
        btnCrit.setOnAction(e -> {
            log.append(SystemLogStream.Level.CRITICAL, "Critical: retry limit reached");
            data.addIn(220);
            data.addOut(220);
            voice.setInputLevel(0.85);
            voice.setOutputLevel(0.85);
        });

        Label title = new Label("AETHERIS CONSOLE");
        title.setTextFill(Color.rgb(200, 250, 255, 0.92));
        title.setFont(Font.font("Segoe UI Semibold", 14));

        HBox top = new HBox(12, title, status);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10, 12, 10, 12));
        top.setStyle("-fx-background-color: rgba(10,20,26,0.55); -fx-border-color: rgba(120,235,255,0.25);");

        VBox right = new VBox(10, heapGauge, heap, data, voice, radar, ticker);
        right.setPadding(new Insets(12));
        right.setAlignment(Pos.TOP_RIGHT);
        VBox.setVgrow(ticker, Priority.NEVER);

        BorderPane content = new BorderPane();
        content.setTop(top);
        content.setLeft(log);
        content.setCenter(center);
        content.setRight(right);
        BorderPane.setMargin(log, new Insets(12));
        BorderPane.setMargin(center, new Insets(12));
        BorderPane.setMargin(right, new Insets(12));
        content.setStyle("-fx-background-color: rgba(0,0,0,0.15);");

        // Projection vibe: glitch + scanner
        GlitchEffectContainer glitch = new GlitchEffectContainer();
        glitch.getChildren().add(content);
        FlickerDecorator.install(glitch, 0.02, 180);

        HolographicScanner scanner = new HolographicScanner();
        scanner.getChildren().add(0, glitch); // put content under the overlay canvas

        // Overlays: particles + connections + scanlines + ring menu
        StackPane root = new StackPane(scanner);
        root.setStyle("-fx-background-color: rgb(6,12,16);");

        // Command history sidebar
        CommandHistorySidebar history = new CommandHistorySidebar();
        history.setOpen(true);
        root.getChildren().add(history);
        StackPane.setAlignment(history, Pos.CENTER_LEFT);

        btnNormal.setOnAction(e -> {
            log.append(SystemLogStream.Level.NORMAL, "Subsystem heartbeat OK");
            history.addCommand("ping");
            data.addIn(60);
            voice.setInputLevel(0.35);
            voice.setOutputLevel(0.20);
        });
        btnWarn.setOnAction(e -> {
            log.append(SystemLogStream.Level.WARNING, "Latency spike detected");
            history.addCommand("analyze --quick");
            data.addOut(120);
            voice.setInputLevel(0.55);
            voice.setOutputLevel(0.35);
        });
        btnCrit.setOnAction(e -> {
            log.append(SystemLogStream.Level.CRITICAL, "Critical: retry limit reached");
            history.addCommand("deploy --force");
            data.addIn(220);
            data.addOut(220);
            voice.setInputLevel(0.85);
            voice.setOutputLevel(0.85);
        });

        ParticleEmitterWidget particles = new ParticleEmitterWidget();
        particles.setVisible(true);
        particles.setTarget(btnNormal);
        root.getChildren().add(particles);
        StackPane.setAlignment(particles, Pos.TOP_LEFT);

        ConnectionNode connection = new ConnectionNode();
        connection.setCurved(true);
        connection.setStrokeWidth(2.0);
        root.getChildren().add(connection);
        StackPane.setAlignment(connection, Pos.TOP_LEFT);
        connection.prefWidthProperty().bind(root.widthProperty());
        connection.prefHeightProperty().bind(root.heightProperty());
        connection.bind(status, heap);

        ScanlineOverlay scanlines = new ScanlineOverlay();
        scanlines.setAlpha(0.14);
        root.getChildren().add(scanlines);

        RingMenu ring = new RingMenu();
        ring.setItems(List.of(
                new RingMenu.Item("PING", () -> { log.append(SystemLogStream.Level.NORMAL, "Ping"); history.addCommand("ping"); }),
                new RingMenu.Item("WARN", () -> { log.append(SystemLogStream.Level.WARNING, "Warning injected"); history.addCommand("warn"); }),
                new RingMenu.Item("CRIT", () -> { log.append(SystemLogStream.Level.CRITICAL, "Critical injected"); history.addCommand("crit"); }),
                new RingMenu.Item("CLEAR", () -> { log.clear(); history.clear(); })
        ));
        root.getChildren().add(ring);
        ring.installOn(root);

        Scene scene = new Scene(root, 1160, 720);
        stage.setTitle("DevLibFX - Holographic UI Demo");
        stage.setScene(scene);
        stage.show();

        // State controller: demonstrate global UI state switching
        StatusStateController stateController = new StatusStateController();
        stateController.bindToRoot(root);
        status.setOnMouseClicked(e -> {
            StatusStateController.State s = stateController.getState();
            StatusStateController.State next = switch (s) {
                case IDLE -> StatusStateController.State.ANALYZING;
                case ANALYZING -> StatusStateController.State.DEPLOYING;
                case DEPLOYING -> StatusStateController.State.IDLE;
            };
            stateController.setState(next);
            status.setText(next.name());
        });

        // Seed a few lines
        log.append(SystemLogStream.Level.NORMAL, "Boot sequence started");
        log.append(SystemLogStream.Level.NORMAL, "Loading UI modules");
        log.append(SystemLogStream.Level.WARNING, "Voice subsystem not configured");
        log.append(SystemLogStream.Level.NORMAL, "Ready");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
