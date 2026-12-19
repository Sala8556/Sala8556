package in.sala8556.virtus;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class App extends Application {
    private final J2534Discovery discovery = new J2534Discovery();
    private final TextArea log = new TextArea();

    @Override
    public void start(Stage stage) {
        Label title = new Label("Virtus Coding Studio");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label subtitle = new Label("Tactrix OpenPort 2.0 • Read-only setup");
        subtitle.setStyle("-fx-text-fill: #9aa4b2;");

        Button scan = new Button("Detect J2534 adapters");
        scan.setDefaultButton(true);
        scan.setOnAction(e -> scanAdapters());

        VBox header = new VBox(8, title, subtitle, new Separator(), scan);
        header.setPadding(new Insets(18));

        log.setEditable(false);
        log.setWrapText(true);
        log.setText("Welcome to Virtus Coding Studio.\\n"
                + "Connect the Tactrix USB adapter and install its official driver.\\n"
                + "This build only inspects Windows J2534 registry entries; it does not communicate with or modify ECUs.\\n");

        VBox content = new VBox(10, header, new Label("Diagnostic log"), log,
                new Label("Safety: no ECU writes, flashing, immobilizer changes, or guessed coding values."));
        content.setPadding(new Insets(12));
        VBox.setVgrow(log, Priority.ALWAYS);

        stage.setTitle("Virtus Coding Studio");
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.setScene(new Scene(content, 860, 600));
        stage.show();
    }

    private void scanAdapters() {
        log.clear();
        log.appendText("Scanning Windows J2534 registry entries...\\n");
        var devices = discovery.findDevices();
        if (devices.isEmpty()) {
            log.appendText("No J2534 registrations found. Check the Tactrix driver installation and DLL registration.\\n");
            return;
        }
        for (var d : devices) {
            log.appendText("\\nDevice: " + d.name()
                    + "\\nVendor: " + d.vendor()
                    + "\\nDLL: " + d.dllPath()
                    + "\\nRegistry: " + d.registryKey() + "\\n");
        }
        log.appendText("\\nDiscovery complete. DLL bitness and adapter communication still need validation.\\n");
    }

    public static void main(String[] args) { launch(args); }
}
