# DataBank project status

## Implemented in repository
- Android Gradle app module under app/.
- Kotlin + Jetpack Compose application screen.
- Room entity, DAO, and database for locally saved SIM balance records.
- Manual entry of SIM label, operator, and remaining GB.
- View saved records newest first and delete by record ID.
- Edit SIM label, operator, and GB while preserving the original recorded timestamp.
- Summary uses the latest snapshot per normalized operator + SIM label rather than adding old and new snapshots together.
- CSV export and restore using a versioned format, with field validation, file-size/record-count limits, and malformed-quote rejection.
- CSV restore preserves timestamps, assigns fresh local IDs, and keeps existing history. Duplicate detection now treats SIM labels and operator names as equal despite case differences or surrounding whitespace, while still checking GB value and timestamp.
- Sharing-domain models for consent requests and local session safety limits, including device-role checks, expiry, byte caps, and revocation.
- Unit tests for balance summaries, backup round-trip, malformed/invalid backup input, empty backups, request validation, authorization, expiry, byte caps, and session revocation.
- Firebase remains excluded.

## Not implemented
- Automatic/live Jio or Airtel balance retrieval.
- Transfer or banking of prepaid GB.
- Remote device-to-device internet sharing.
- VPN/relay server or carrier zero-rating/partner integration.
- PostHog SDK integration.
- Production authentication or a remote backend for device pairing.

## Verification
- Latest verified commit at status-file update: dda76016a1cdc4323b513a24f2e5d26d66fa3df5.
- GitHub Actions run 48954061560 completed successfully after the balance input test assertion was fixed. A subsequent restore-duplicate normalization change has been committed and its CI run is pending.
- Run 48954061560 unit-test step: success.
- Run 48954061560 Debug APK assembly: success.
- Run 48954061560 APK upload: success. Check that run's Artifacts section for the current download and expiry.
- This is CI build/unit-test verification, not a real-device/emulator test or a security audit.
- The displayed total is based on manually entered records, not a carrier-verified pooled balance.

## Next stages
1. Continue testing data-entry, history, edit, delete, and backup/restore edge cases.
2. Improve SIM identity management so users can distinguish multiple SIMs from the same operator.
3. Design authenticated, consent-based device pairing before any network-sharing prototype.
4. Research operator partnership options separately before attempting real GB banking.
