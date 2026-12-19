package in.sala8556.virtus;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/** Read-only discovery of registered J2534 PassThru devices. */
public final class J2534Discovery {
    private static final String KEY_64 = "HKLM\\SOFTWARE\\PassThruSupport.04.04";
    private static final String KEY_32 = "HKLM\\SOFTWARE\\WOW6432Node\\PassThruSupport.04.04";

    public List<J2534Device> findDevices() {
        List<J2534Device> result = new ArrayList<>();
        readRegistry(KEY_64, result);
        readRegistry(KEY_32, result);
        return result;
    }

    private void readRegistry(String key, List<J2534Device> out) {
        try {
            Process p = new ProcessBuilder("reg", "query", key, "/s").redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String currentKey = "";
                String name = null, vendor = null, dll = null;
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("HKEY_")) {
                        if (name != null || dll != null) out.add(new J2534Device(
                                valueOr(name, "Unnamed J2534 device"),
                                valueOr(vendor, "Unknown vendor"),
                                valueOr(dll, "DLL path not registered"), currentKey));
                        currentKey = trimmed;
                        name = vendor = dll = null;
                    } else if (trimmed.startsWith("FunctionLibrary")) {
                        dll = registryValue(trimmed);
                    } else if (trimmed.startsWith("Name")) {
                        name = registryValue(trimmed);
                    } else if (trimmed.startsWith("Vendor")) {
                        vendor = registryValue(trimmed);
                    }
                }
                if (name != null || dll != null) out.add(new J2534Device(
                        valueOr(name, "Unnamed J2534 device"),
                        valueOr(vendor, "Unknown vendor"),
                        valueOr(dll, "DLL path not registered"), currentKey));
            }
            p.waitFor();
        } catch (Exception ignored) {
            // Missing registry view or restricted environment: skip without changing anything.
        }
    }

    private static String registryValue(String line) {
        String[] parts = line.split("\\s{2,}", 3);
        return parts.length == 3 ? parts[2].trim() : null;
    }

    private static String valueOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
