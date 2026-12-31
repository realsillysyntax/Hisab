# Quarantined Legacy `com.example` Source Files

These 31 Kotlin files (28 main + 3 test) were quarantined from Android source sets on 2026-12-31 to resolve the `:app:kspDebugKotlin` `[MissingType]` failure on `com.example.data.local.HisabDatabase`.

## Recoverable Backup
- Archive: `legacy_quarantine/com_example_backup_2026-12-31.tar.gz` (31 files, 162K)
- Moved directories:
  - `app/src/main/java/com/example` -> `legacy_quarantine/main/java/com/example` (28 files)
  - `app/src/test/java/com/example` -> `legacy_quarantine/test/java/com/example` (3 files)

## Why They Were Quarantined
- The active application package is `com.zakiahasan.hisab` (110 files, `HisabDatabase` v5, `AndroidManifest.xml`, `namespace`, and `applicationId`).
- Zero references to `com.example` existed in `com.zakiahasan.hisab`, `debug/`, `release/`, `androidTest/`, `res/`, `AndroidManifest.xml`, or Gradle scripts.
- `com.example.data.local.HisabDatabase` (v6) declared 21 entities and 2 DAOs, but 17 required types (16 core entities plus `HisabDao`) do not exist under `com.example/`.
- Keeping them in `app/src/` caused Room/KSP to fail on the missing types.

## How to Restore (if ever needed)
Extract the archive from the repository root:

```bash
tar -xzf legacy_quarantine/com_example_backup_2026-12-31.tar.gz
```
