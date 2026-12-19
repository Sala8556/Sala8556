package in.sala8556.virtus;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class App extends Application {
    private final J2534Discovery discovery = new J2534Discovery();
    private final TextArea log = new TextArea();
    private final ListView<String> ecuList = new ListView<>();
    private final TableView<CodingRow> codingTable = new TableView<>();
    private final Label adapterStatus = new Label("Adapter: not checked");
    private final Label vehicleStatus = new Label("Vehicle: not identified");
    private final Button scanEcus = new Button("Scan ECUs");
    private final Button readCoding = new Button("Read coding");
    private final Button writeCoding = new Button("Write selected changes");

    @Override public void start(Stage stage) {
        Label title = new Label("Virtus Coding Studio");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;");
        Label sub = new Label("VAG diagnostics • J2534 interface • coding & adaptation workspace");
        sub.setStyle("-fx-text-fill: #9aa4b2;");
        VBox header = new VBox(6, title, sub, new Separator(), new HBox(20, adapterStatus, vehicleStatus));
        header.setPadding(new Insets(18));

        TabPane tabs = new TabPane();
        tabs.getTabs().add(tab("Dashboard", dashboardPane()));
        tabs.getTabs().add(tab("Unlock features", codingPane()));
        tabs.getTabs().add(tab("Backup", backupPane()));
        tabs.getTabs().add(tab("ECU overview", ecuPane()));
        tabs.getTabs().add(tab("Connection", connectionPane()));
        tabs.getTabs().add(tab("Log", log));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        log.setEditable(false);
        log.setWrapText(true);
        log.setText("Virtus Coding Studio started.\n"
                + "Connect the Tactrix OpenPort 2.0 and install its official J2534 driver.\n"
                + "Adapter registry discovery is available. ECU communication and coding writes are not enabled in this build.\n");

        VBox root = new VBox(8, header, tabs);
        root.setPadding(new Insets(8, 14, 14, 14));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        stage.setTitle("Virtus Coding Studio");
        stage.setMinWidth(940); stage.setMinHeight(680);
        stage.setScene(new Scene(root, 1080, 760));
        stage.show();
    }

    private Tab tab(String name, javafx.scene.Node node) {
        Tab t = new Tab(name, node); return t;
    }

    private VBox dashboardPane() {
        Label connection = new Label("USB adapter: Not checked");
        Label vehicle = new Label("Vehicle link: Not established");
        Label health = new Label("ECU health: Not read");
        Label ping = new Label("Diagnostic ping: Not run");
        Button connect = new Button("Check USB / J2534 connection");
        connect.setOnAction(e -> {
            scanAdapters();
            connection.setText(adapterStatus.getText());
            vehicle.setText("Vehicle link: Not established (live J2534 session not implemented)");
            health.setText("ECU health: Not available until ECU communication is implemented");
            ping.setText("Diagnostic ping: Not run — no live vehicle session");
        });
        Button pingButton = new Button("Ping vehicle");
        pingButton.setDisable(true);
        VBox box = new VBox(14, new Label("Vehicle connection & health"),
                connect, pingButton, new Separator(), connection, vehicle, health, ping,
                new Label("A registry match confirms only that a J2534 driver is installed. It is not proof that the car is connected."));
        box.setPadding(new Insets(18));
        return box;
    }

    private VBox connectionPane() {
        Button detect = new Button("Detect J2534 adapters");
        detect.setOnAction(e -> scanAdapters());
        Button clear = new Button("Clear log");
        clear.setOnAction(e -> log.clear());
        Label note = new Label("Supported interface target: Tactrix OpenPort 2.0 (J2534). "
                + "The installed DLL must match the application's architecture.");
        note.setWrapText(true);
        VBox box = new VBox(12, new Label("Interface connection"), detect, clear, note,
                new Separator(), new Label("Vehicle connection prerequisites"),
                new Label("• Ignition ON, engine OFF for identification\n• Stable regulated battery support before any coding operation\n"
                        + "• Do not disconnect the adapter during a diagnostic session"));
        box.setPadding(new Insets(18));
        return box;
    }

    private VBox ecuPane() {
        ecuList.setItems(FXCollections.observableArrayList(
                "No ECU scan has been performed",
                "Expected VAG modules (not confirmed): 01 Engine",
                "02 Transmission • 03 ABS • 09 Central Electrics",
                "17 Instruments • 19 CAN Gateway • 5F Information Electronics"));
        scanEcus.setOnAction(e -> {
            log.appendText("\nECU scan requested. J2534 transport / ISO-TP scanner is not yet connected in this build. No ECU has been queried.\n");
            ecuList.getItems().setAll("No ECU scan result — transport unavailable");
        });
        VBox box = new VBox(10, new Label("Detected control modules"), scanEcus, ecuList,
                new Label("ECU health and ping require a live J2534 diagnostic session; driver detection alone is not vehicle connectivity."));
        box.setPadding(new Insets(18)); VBox.setVgrow(ecuList, Priority.ALWAYS); return box;
    }

    private VBox codingPane() {
        TableColumn<CodingRow, String> module = new TableColumn<>("ECU");
        module.setCellValueFactory(v -> v.getValue().moduleProperty());
        TableColumn<CodingRow, String> channel = new TableColumn<>("Coding / adaptation");
        channel.setCellValueFactory(v -> v.getValue().channelProperty());
        TableColumn<CodingRow, String> value = new TableColumn<>("Current / proposed value");
        value.setCellValueFactory(v -> v.getValue().valueProperty());
        TableColumn<CodingRow, String> state = new TableColumn<>("Validation");
        state.setCellValueFactory(v -> v.getValue().stateProperty());
        codingTable.getColumns().setAll(module, channel, value, state);
        codingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        codingTable.setPlaceholder(new Label("No ECU-specific coding channels loaded."));
        codingTable.setItems(FXCollections.observableArrayList(
                FeatureCatalog.FEATURES.stream()
                    .map(x -> new CodingRow(x.target(), x.name(), "Not read", "Needs ECU/software match"))
                    .toList()));
        readCoding.setOnAction(e -> log.appendText("\nRead coding requested. No ECU transport is active yet.\n"));
        writeCoding.setDisable(true);
        writeCoding.setOnAction(e -> log.appendText("\nWrite blocked: no ECU identity, backup, or validated coding definition is available.\n"));
        Label safety = new Label("Editable values will be enabled only for ECU/channel definitions verified against the detected part number and software version. "
                + "No guessed long-coding bytes or adaptation values will be written.");
        safety.setWrapText(true);
        VBox box = new VBox(10, new Label("Unlock features"), new HBox(10, readCoding, writeCoding), codingTable, safety);
        box.setPadding(new Insets(18)); VBox.setVgrow(codingTable, Priority.ALWAYS); return box;
    }

    private VBox backupPane() {
        Button backup = new Button("Download current coding as ZIP");
        Button restore = new Button("Restore coding backup");
        backup.setDisable(true); restore.setDisable(true);
        Label note = new Label("The ZIP will contain the actual coding/adaptation values read from your car, ECU identifiers and a manifest. "
                + "It will not contain invented defaults. Backup export stays disabled until live ECU read support is available.");
        note.setWrapText(true);
        VBox box = new VBox(12, new Label("Coding backup (ZIP)"), backup, restore, note);
        box.setPadding(new Insets(18)); return box;
    }

    private void scanAdapters() {
        log.appendText("\nScanning Windows J2534 registry entries...\n");
        var devices = discovery.findDevices();
        if (devices.isEmpty()) {
            adapterStatus.setText("Adapter: not found");
            log.appendText("No J2534 registrations found. Check the Tactrix driver and DLL registration.\n");
            return;
        }
        adapterStatus.setText("Adapter: " + devices.size() + " J2534 registration(s) found");
        for (var d : devices) log.appendText("\nDevice: " + d.name() + "\nVendor: " + d.vendor()
                + "\nDLL: " + d.dllPath() + "\nRegistry: " + d.registryKey() + "\n");
        log.appendText("\nRegistry discovery complete. This does not yet confirm a live vehicle connection.\n");
    }

    public static void main(String[] args) { launch(args); }
}
