# DataBank

DataBank is an Android project exploring responsible SIM-data tracking and consent-based internet sharing. The long-term idea is to help people make better use of available mobile connectivity without keeping a phone hotspot active all day.

## What this version actually does

Version 0.2.0 is an offline-first SIM balance notebook:
- Add a SIM label, operator, and remaining-data amount manually.
- Store records locally with Room.
- View saved snapshots newest first.
- Edit an existing record without changing its original saved date/time.
- Delete an incorrect record.
- Show the latest balance snapshot per SIM identity, rather than adding old and new snapshots together.
- Export history to a versioned CSV backup and restore from a supported CSV file.
- Restore adds imported records and keeps existing history; imported records receive fresh local database IDs while retaining their recorded timestamps. Exact duplicates are skipped using trimmed, case-insensitive SIM label and operator matching plus the recorded GB value and timestamp.
- Sharing-domain models describe consent, expiry, byte limits, and revocation; they are local safety logic only and do not connect devices.
- No account, cloud server, or paid service is required for local tracking and file backup.

**Important:** balances are manually entered records. They are not live Jio/Airtel balances, do not reserve or bank operator data, and cannot be transferred or redeemed as GB.

## Long-term direction

1. Improve SIM inventory, balance history, and local backup/restore.
2. Add authenticated consent-based sharing requests between distant devices, when both devices have a working network path.
3. Build a relay/VPN-based sharing prototype only after secure pairing, Android permission flows, and carrier-plan checks.
4. Operator-authorized data banking only if a carrier provides a supported commercial/API mechanism.

A remote phone cannot receive internet through the app if it has absolutely no network path to reach the DataBank service. A relay server also cannot turn unused prepaid GB into stored GB. These are network/operator constraints, not missing Android permissions.

## Build and verification

Open the repository in Android Studio (JDK 17). The Android application module is app/. GitHub Actions runs unit tests and assembles a debug APK.

Latest verified run: [GitHub Actions #50](https://github.com/gulzaar9771/DATA-BANK-/actions/runs/48954061560) — unit tests, Debug APK assembly, and artifact upload all succeeded after the nullable balance-test assertion was corrected. This verifies CI build/tests, not real-device testing. Check the run's Artifacts section for the current APK download and expiry.

## Privacy and safety

- Firebase is intentionally excluded.
- Do not collect phone numbers, passwords, OTPs, SIM PINs, or operator account credentials.
- Any future sharing feature must require explicit consent from both device owners, show data-use estimates, and support immediate disconnect.
- PostHog is not integrated yet. Analytics should be added only after reviewing the events and privacy implications.

## Current limitations

No remote sharing, VPN tunnel, live operator balance lookup, GB banking, or carrier integration is implemented in this version. A successful CI build is not proof of real-device compatibility or production readiness.
