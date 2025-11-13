package com.bangs.luggage;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AirportLuggageApp extends Application {

    private final Logger logger = new Logger();
    private final LogMeta meta = new LogMeta();

    private TextArea outputArea;
    private Spinner<Integer> stationsSpinner; // N
    private Spinner<Integer> agvsSpinner;     // K
    private Spinner<Integer> tasksSpinner;    // M
    private Button simButton;
    private HBox simControls;                // top panel, hidden until option 6

    @Override
    public void start(Stage stage) {
        stage.setTitle("Airport Luggage Management – GUI");

        // --- Simulation controls (initially hidden, shown via option 6) ---
        simControls = createSimulationControls();
        simControls.setVisible(false);
        simControls.setManaged(false); // don't take space when hidden

        // --- Left menu (options 1–6) ---
        VBox menuButtons = createMenuButtons(simControls);
        menuButtons.setPadding(new Insets(10));
        menuButtons.setSpacing(8);
        menuButtons.setPrefWidth(260);

        // --- Center output area ---
        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(false);
        outputArea.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 11;");
        BorderPane.setMargin(outputArea, new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(simControls);
        root.setLeft(menuButtons);
        root.setCenter(outputArea);

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.show();
    }

    // ===================== SIMULATION CONTROLS (Top, for option 6) =====================
    private HBox createSimulationControls() {
        stationsSpinner = new Spinner<>(1, 10, 2);
        agvsSpinner     = new Spinner<>(1, 50, 7);
        tasksSpinner    = new Spinner<>(1, 100, 15);

        stationsSpinner.setEditable(true);
        agvsSpinner.setEditable(true);
        tasksSpinner.setEditable(true);

        simButton = new Button("Run Charging & Task Simulation");
        simButton.setOnAction(e -> runSimulationInBackground());

        HBox top = new HBox(10,
                new Label("Stations (N):"), stationsSpinner,
                new Label("AGVs (K):"), agvsSpinner,
                new Label("Tasks (M):"), tasksSpinner,
                simButton
        );
        top.setPadding(new Insets(10));
        top.setAlignment(Pos.CENTER_LEFT);
        return top;
    }

    // ===================== LEFT MENU BUTTONS (Options 1–6) =====================
    private VBox createMenuButtons(HBox simControls) {
        Button b1 = new Button("1) Open logs (equipment/date)");
        b1.setMaxWidth(Double.MAX_VALUE);
        b1.setOnAction(e -> handleOpenLogs());

        Button b2 = new Button("2) Create file");
        b2.setMaxWidth(Double.MAX_VALUE);
        b2.setOnAction(e -> handleCreateFile());

        Button b3 = new Button("3) Move / rename file");
        b3.setMaxWidth(Double.MAX_VALUE);
        b3.setOnAction(e -> handleMoveFile());

        Button b4 = new Button("4) Delete file");
        b4.setMaxWidth(Double.MAX_VALUE);
        b4.setOnAction(e -> handleDeleteFile());

        Button b5 = new Button("5) Archive logs (ZIP)");
        b5.setMaxWidth(Double.MAX_VALUE);
        b5.setOnAction(e -> handleArchiveLogs());

        // NEW: option 6 only reveals the simulation panel
        Button b6 = new Button("6) Simulation (Charging + Tasks)");
        b6.setMaxWidth(Double.MAX_VALUE);
        b6.setOnAction(e -> {
            simControls.setVisible(true);
            simControls.setManaged(true);
            appendLine("\n[SIM] Simulation panel enabled. Configure N/K/M and click 'Run Charging & Task Simulation'.");
        });

        return new VBox(8, b1, b2, b3, b4, b5, b6);
    }

    // ===================== OPTION 1: OPEN LOGS =====================
    private void handleOpenLogs() {
        try {
            ChoiceDialog<String> choiceDlg =
                    new ChoiceDialog<>("By equipment", "By equipment", "By date");
            choiceDlg.setTitle("Open logs");
            choiceDlg.setHeaderText("Open logs by:");
            choiceDlg.setContentText("Choose:");

            Optional<String> choice = choiceDlg.showAndWait();
            if (choice.isEmpty()) return;

            List<Path> results;

            if (choice.get().equals("By equipment")) {
                TextInputDialog input = new TextInputDialog("TUG-07");
                input.setTitle("Open logs by equipment");
                input.setHeaderText("Enter equipment name or ID (e.g., TUG-07):");
                Optional<String> equip = input.showAndWait();
                if (equip.isEmpty() || equip.get().isBlank()) return;

                results = logger.findByEquipmentName(equip.get().trim());

            } else {
                TextInputDialog input = new TextInputDialog(LocalDate.now().toString());
                input.setTitle("Open logs by date");
                input.setHeaderText("Enter date (YYYY-MM-DD):");
                Optional<String> dateStr = input.showAndWait();
                if (dateStr.isEmpty() || dateStr.get().isBlank()) return;

                LocalDate date = LocalDate.parse(dateStr.get().trim());
                results = logger.findByDate(date);
            }

            if (results.isEmpty()) {
                appendLine("[LOGS] No matching log files found.");
                return;
            }

            ChoiceDialog<Path> fileDlg = new ChoiceDialog<>(results.get(0), results);
            fileDlg.setTitle("Select log file");
            fileDlg.setHeaderText("Choose a log file to open:");
            Optional<Path> selected = fileDlg.showAndWait();
            if (selected.isEmpty()) return;

            appendLine("\n--- BEGIN LOG: " + selected.get() + " ---");
            logger.open(selected.get()).forEach(this::appendLine);
            appendLine("--- END LOG ---");

        } catch (Exception ex) {
            showError("Open logs failed", ex);
        }
    }

    // ===================== OPTION 2: CREATE FILE =====================
    private void handleCreateFile() {
        TextInputDialog input = new TextInputDialog("logs/demo_created.log");
        input.setTitle("Create file");
        input.setHeaderText("Enter file path to create (e.g., logs/demo_created.log):");
        Optional<String> pathStr = input.showAndWait();
        if (pathStr.isEmpty() || pathStr.get().isBlank()) return;

        try {
            Path created = meta.create(Path.of(pathStr.get().trim()));
            appendLine("[META] Created: " + created.toAbsolutePath());
        } catch (Exception ex) {
            showError("Create file failed", ex);
        }
    }

    // ===================== OPTION 3: MOVE / RENAME FILE =====================
    private void handleMoveFile() {
        TextInputDialog srcDlg = new TextInputDialog("logs/source.log");
        srcDlg.setTitle("Move file");
        srcDlg.setHeaderText("Enter source path:");
        Optional<String> srcStr = srcDlg.showAndWait();
        if (srcStr.isEmpty() || srcStr.get().isBlank()) return;

        TextInputDialog dstDlg = new TextInputDialog("logs/dest.log");
        dstDlg.setTitle("Move file");
        dstDlg.setHeaderText("Enter destination path:");
        Optional<String> dstStr = dstDlg.showAndWait();
        if (dstStr.isEmpty() || dstStr.get().isBlank()) return;

        try {
            Path moved = meta.move(Path.of(srcStr.get().trim()), Path.of(dstStr.get().trim()));
            appendLine("[META] Moved to: " + moved.toAbsolutePath());
        } catch (Exception ex) {
            showError("Move file failed", ex);
        }
    }

    // ===================== OPTION 4: DELETE FILE =====================
    private void handleDeleteFile() {
        TextInputDialog input = new TextInputDialog("logs/to_delete.log");
        input.setTitle("Delete file");
        input.setHeaderText("Enter file path to delete:");
        Optional<String> pathStr = input.showAndWait();
        if (pathStr.isEmpty() || pathStr.get().isBlank()) return;

        try {
            Path p = Path.of(pathStr.get().trim());
            meta.delete(p);
            appendLine("[META] Deleted (if existed): " + p.toAbsolutePath());
        } catch (Exception ex) {
            showError("Delete file failed", ex);
        }
    }

    // ===================== OPTION 5: ARCHIVE LOGS (ZIP BY DATE) =====================
    private void handleArchiveLogs() {
        TextInputDialog dateDlg = new TextInputDialog(LocalDate.now().toString());
        dateDlg.setTitle("Archive logs");
        dateDlg.setHeaderText("Enter date to archive (YYYY-MM-DD):");
        Optional<String> dateStr = dateDlg.showAndWait();
        if (dateStr.isEmpty() || dateStr.get().isBlank()) return;

        try {
            LocalDate date = LocalDate.parse(dateStr.get().trim());
            List<Path> files = logger.findByDate(date);
            if (files.isEmpty()) {
                appendLine("[ARCHIVE] No logs found for that date.");
                return;
            }

            TextInputDialog outDlg = new TextInputDialog("archive/" + date + ".zip");
            outDlg.setTitle("Archive logs");
            outDlg.setHeaderText("Enter output zip path:");
            Optional<String> outStr = outDlg.showAndWait();
            if (outStr.isEmpty() || outStr.get().isBlank()) return;

            Path zip = meta.archiveToZip(Path.of(outStr.get().trim()), files.toArray(Path[]::new));
            appendLine("[ARCHIVE] Archived to: " + zip.toAbsolutePath());
        } catch (Exception ex) {
            showError("Archive logs failed", ex);
        }
    }

    // ===================== OPTION 6: SIMULATE CHARGING + TASKS =====================
    private void runSimulationInBackground() {
        int N = stationsSpinner.getValue();
        int K = agvsSpinner.getValue();
        int M = tasksSpinner.getValue();

        simButton.setDisable(true);
        appendLine("\n[SIM] Running simulation with N=" + N + " stations, K=" + K + " AGVs, M=" + M + " tasks...");

        Thread t = new Thread(() -> {
            try {
                // 1) Charging simulation (discrete-event)
                ChargingSim cSim = new ChargingSim(logger);
                List<ChargingSim.ChargeResult> chargeResults = cSim.simulateCharging(N, K);

                // Sort by station, then by start time
                chargeResults.sort(
                        Comparator.comparingInt((ChargingSim.ChargeResult r) -> r.stationId)
                                .thenComparingInt(r -> r.startMin)
                );

                // 2) Concurrent tasks
                ConcurrentTasksRunner runner = new ConcurrentTasksRunner(logger);
                var agvs = runner.makeAgvs(K);
                var tasks = runner.makeRandomTasks(M);

                long t0 = System.currentTimeMillis();
                runner.runParallel(tasks, agvs);
                long t1 = System.currentTimeMillis();
                double simMinutes = (t1 - t0) / (double) ConcurrentTasksRunner.TIME_SCALE_MS_PER_MIN;

                Platform.runLater(() -> {
                    printChargingResults(chargeResults);
                    printTaskSummary(tasks, simMinutes, t1 - t0);
                    simButton.setDisable(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showError("Simulation failed", ex);
                    simButton.setDisable(false);
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void printChargingResults(List<ChargingSim.ChargeResult> results) {
        appendLine("\n[SIM] Charging results (AGV / cs / arr / batt / wait / chg / start→end):");

        for (var r : results) {
            String line = String.format(
                    "  %-8s cs=%-2d arr=%3d' batt=%3d%% wait=%3d' chg=%3d' %3d'→%-3d'",
                    r.agvId,
                    r.stationId,
                    r.arrivalMin,
                    r.initialBattery,
                    r.waitMin,
                    r.chargeMin,
                    r.startMin,
                    r.endMin
            );
            appendLine(line);
        }

        long waited15 = results.stream().filter(r -> r.waitMin >= 15).count();
        appendLine("[SIM] AGVs with wait >= 15 min: " + waited15 + " / " + results.size());
    }

    private void printTaskSummary(List<com.bangs.luggage.Task> tasks,
                                  double simMinutes,
                                  long realMillis) {
        long done = tasks.stream()
                .filter(t -> t.getStatus() == com.bangs.luggage.Task.Status.DONE)
                .count();

        appendLine("\n[SIM] Tasks summary:");
        appendLine("  DONE: " + done + " / " + tasks.size());
        appendLine(String.format(
                "  Elapsed ~%.1f simulated minutes (%.1fs real).",
                simMinutes, realMillis / 1000.0
        ));
    }

    // ===================== HELPERS =====================
    private void appendLine(String s) {
        outputArea.appendText(s + System.lineSeparator());
    }

    private void showError(String title, Exception ex) {
        appendLine("[ERROR] " + title + ": " + ex.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(ex.toString());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
