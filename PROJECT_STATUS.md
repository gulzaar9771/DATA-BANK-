# DataBank project status

## Implemented in repository
- Android Gradle app module under app/.
- Kotlin + Jetpack Compose application screen.
- Room entity, DAO, and database for locally saved SIM balance records.
- Manual entry of SIM label, operator, and remaining GB.
- View and delete saved records.
- Summary uses the latest snapshot per SIM identity rather than adding old and new snapshots together.
- Sharing-domain models for consent requests and local session safety limits, including device-role checks, expiry, byte caps, and revocation.
- Unit tests for balance summaries, request validation, authorization, expiry, byte caps, and session revocation.
- Firebase remains excluded.

## Not implemented
- Automatic/live Jio or Airtel balance retrieval.
- Transfer or banking of prepaid GB.
- Remote device-to-device internet sharing.
- VPN/relay server or carrier zero-rating/partner integration.
- PostHog SDK integration.
- Production authentication or a remote backend for device pairing.

## Verification
- Latest commit at time of CI run: 5f954a8ff8862b391928a5743759a64dbfb2797c.
- GitHub Actions run 48951281654 completed successfully.
- Unit-test step: success.
- Debug APK assembly: success.
- APK upload: success; artifact name databank-debug-apk, available until 2026-12-26.
- This is CI build/unit-test verification, not a real-device/emulator test or a security audit.
- The displayed total is based on manually entered records, not a carrier-verified pooled balance.

## Next stages
1. Improve the SIM history experience and make record corrections/export safe.
2. Add local backup/restore that does not require a paid cloud service.
3. Design authenticated, consent-based device pairing before any network-sharing prototype.
4. Research operator partnership options separately before attempting real GB banking.
