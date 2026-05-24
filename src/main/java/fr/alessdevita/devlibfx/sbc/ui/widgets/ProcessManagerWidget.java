package fr.alessdevita.devlibfx.sbc.ui.widgets;

import fr.alessdevita.devlibfx.sbc.bridge.SystemInterface;
import fr.alessdevita.devlibfx.sbc.ui.safety.CriticalActionGuard;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Dynamic process list with terminate action (suspend is OS-native, not implemented here).
 */
public class ProcessManagerWidget extends BorderPane {

    public static class Row {
        final long pid;
        final String command;

        Row(long pid, String command) {
            this.pid = pid;
            this.command = command;
        }
    }

    private final ObservableList<Row> rows = FXCollections.observableArrayList();
    private final TableView<Row> table = new TableView<>(rows);

    public ProcessManagerWidget(SystemInterface system, CriticalActionGuard guard) {
        setPadding(new Insets(8));
        setStyle("-fx-background-color: rgba(10,20,26,0.55); -fx-border-color: rgba(120,235,255,0.25);");

        TableColumn<Row, Number> pid = new TableColumn<>("PID");
        pid.setCellValueFactory(v -> new ReadOnlyLongWrapper(v.getValue().pid));
        pid.setPrefWidth(90);

        TableColumn<Row, String> cmd = new TableColumn<>("Command");
        cmd.setCellValueFactory(v -> new ReadOnlyStringWrapper(v.getValue().command));
        cmd.setPrefWidth(340);

        TableColumn<Row, String> action = new TableColumn<>("Action");
        action.setPrefWidth(130);
        action.setCellFactory(col -> new TableCell<>() {
            private final Button kill = new Button("Kill");
            {
                kill.setStyle("-fx-background-color: rgba(255,95,95,0.18); -fx-text-fill: rgba(200,250,255,0.92); " +
                        "-fx-border-color: rgba(255,95,95,0.55); -fx-border-radius: 6; -fx-background-radius: 6;");
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Row r = getTableView().getItems().get(getIndex());
                kill.setOnAction(e -> {
                    if (guard != null) {
                        guard.confirm("Terminate process PID " + r.pid + "?\n" + r.command, 3,
                                () -> system.terminateProcess(r.pid));
                    } else {
                        system.terminateProcess(r.pid);
                    }
                });
                setGraphic(kill);
            }
        });

        table.getColumns().addAll(pid, cmd, action);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: rgba(0,0,0,0.18); -fx-control-inner-background: rgba(0,0,0,0.18);");

        Button refresh = new Button("Refresh");
        refresh.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(120,235,255,0.35); -fx-border-radius: 6; -fx-background-radius: 6;");
        refresh.setOnAction(e -> refresh());

        HBox top = new HBox(10, refresh);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 8, 0));

        setTop(top);
        setCenter(table);

        refresh();
    }

    public void refresh() {
        // best effort: list processes + command if known
        Platform.runLater(() -> {
            rows.setAll(ProcessHandle.allProcesses()
                    .map(ph -> {
                        String cmd = ph.info().command().orElse("");
                        String args = ph.info().arguments().map(a -> String.join(" ", a)).orElse("");
                        String combined = (cmd + " " + args).trim();
                        if (combined.isBlank()) combined = "<unknown>";
                        return new Row(ph.pid(), combined);
                    })
                    .sorted(Comparator.comparingLong(r -> r.pid))
                    .limit(2500)
                    .collect(Collectors.toList()));
        });
    }
}
