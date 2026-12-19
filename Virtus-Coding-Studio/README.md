# Virtus Coding Studio

A JavaFX desktop starter for safe, read-only discovery of a Volkswagen Virtus diagnostic interface, targeting Tactrix OpenPort 2.0 through its installed J2534 driver.

## Current scope (0.1.0)
- JavaFX desktop GUI.
- Read-only discovery of Windows J2534 PassThru registry registrations.
- Displays device name, vendor and registered DLL path.
- Does not connect to or write to vehicle ECUs yet.
- No coding/adaptation values are bundled: these must be verified against the exact ECU hardware, software and dataset.

## Requirements
- Windows 10/11
- Java 17+
- Tactrix OpenPort 2.0 driver installed

## Run
Install Gradle 8.10+ and run:
```powershell
gradle run
```

## Safety
This starter does not write coding/adaptations, flash firmware, change immobilizer/security settings, or guess feature values. Before any future coding support, verify DLL bitness, ECU identity, supported diagnostic services, and capture original configuration backups. Use a suitable battery support supply before any future authorized coding session.

## Roadmap
1. J2534 interface discovery and DLL architecture validation.
2. J2534 open/connect and read-only ECU identification.
3. Read-only supported coding/adaptation discovery.
4. Verified, vehicle-specific feature definitions and backup/restore.
5. Carefully gated writes with validation and rollback.
