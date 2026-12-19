package in.sala8556.virtus;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public final class CodingRow {
    private final StringProperty module = new SimpleStringProperty();
    private final StringProperty channel = new SimpleStringProperty();
    private final StringProperty value = new SimpleStringProperty();
    private final StringProperty state = new SimpleStringProperty();

    public CodingRow(String module, String channel, String value, String state) {
        this.module.set(module);
        this.channel.set(channel);
        this.value.set(value);
        this.state.set(state);
    }
    public StringProperty moduleProperty() { return module; }
    public StringProperty channelProperty() { return channel; }
    public StringProperty valueProperty() { return value; }
    public StringProperty stateProperty() { return state; }
}
