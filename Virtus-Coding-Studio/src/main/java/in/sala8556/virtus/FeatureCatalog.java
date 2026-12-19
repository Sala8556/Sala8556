package in.sala8556.virtus;

import java.util.List;

/**
 * Candidate feature index for the India-market Volkswagen Virtus.
 * These are discovery hints, not confirmed coding instructions. Exact ECU
 * part number, software version and dataset must match before a channel
 * can be exposed as writable.
 */
public final class FeatureCatalog {
    private FeatureCatalog() {}

    public record Feature(String name, String target, String family, String validation) {}

    public static final List<Feature> FEATURES = List.of(
        new Feature("Needle sweep / staging", "17 - Instruments", "Cluster / VAG UDS",
            "Requires exact cluster software and supported adaptation channel"),
        new Feature("Coming Home lighting", "09 - Central Electrics", "BCM / VAG UDS",
            "Requires BCM dataset match; check light sensor and switch configuration"),
        new Feature("Leaving Home lighting", "09 - Central Electrics", "BCM / VAG UDS",
            "Requires BCM dataset match; check light sensor and switch configuration"),
        new Feature("DRL behaviour", "09 - Central Electrics", "BCM / VAG UDS",
            "Market and homologation dependent; verify lamp configuration"),
        new Feature("Automatic door locking / unlocking", "09 - Central Electrics", "BCM / VAG UDS",
            "Requires supported adaptation channel"),
        new Feature("Acoustic lock / unlock confirmation (horn)", "09 - Central Electrics", "BCM / VAG UDS",
            "Market, alarm equipment and BCM dataset dependent; confirm exact supported channel"),
        new Feature("Comfort window operation", "09 - Central Electrics", "BCM / VAG UDS",
            "Requires BCM and door-module compatibility"),
        new Feature("Gear display / cluster presentation", "17 - Instruments", "Cluster / VAG UDS",
            "Requires transmission and cluster dataset compatibility")
    );
}
