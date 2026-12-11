# DataBank

DataBank is an Android project exploring responsible SIM-data tracking and consent-based internet sharing. The long-term idea is to help people make better use of available mobile connectivity without keeping a phone hotspot active all day.

## What this version actually does

Version 0.2.0 starts with an offline-first SIM balance notebook:
- Add a SIM label, operator, and remaining-data amount.
- Store records locally with Room.
- View saved records and delete incorrect entries.
- No account, cloud server, or paid service is required for this local feature.

**Important:** balances are manually entered records. They are not live Jio/Airtel balances, do not reserve or bank operator data, and cannot be transferred or redeemed as GB.

## Long-term direction

1. SIM inventory and balance history.
2. Consent-based sharing requests between distant devices, when both devices have a working network path.
3. A relay/VPN-based sharing prototype, subject to Android, carrier-plan, security, and server-cost constraints.
4. Operator-authorized data banking only if a carrier provides a supported commercial/API mechanism.

A remote phone cannot receive internet through the app if it has absolutely no network path to reach the DataBank service. A relay server also cannot turn unused prepaid GB into stored GB. These are network/operator constraints, not missing Android permissions.

## Build

Open the repository in Android Studio (JDK 17). The Android application module is app/. CI is configured to run unit tests and assemble a debug APK. No Gradle wrapper is currently committed; CI uses its installed Gradle distribution.

## Privacy and safety

- Firebase is intentionally excluded.
- Do not collect phone numbers, passwords, OTPs, or operator account credentials.
- Any future sharing feature must require explicit consent from both device owners, show data-use estimates, and support immediate disconnect.
- PostHog is not integrated yet. Analytics should be added only after reviewing the events and privacy implications.

## Current limitations

No remote sharing, VPN tunnel, live operator balance lookup, GB banking, or carrier integration is implemented in this version. Build and device testing results must be reported separately; do not assume a successful build until CI completes.
