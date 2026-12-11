# DataBank project status

## Implemented in repository
- Android Gradle app module under app/.
- Kotlin + Jetpack Compose application screen.
- Room entity, DAO, and database for locally saved SIM balance records.
- Manual entry of SIM label, operator, and remaining GB.
- View and delete saved records.
- Firebase remains excluded.

## Not implemented
- Automatic/live Jio or Airtel balance retrieval.
- Transfer or banking of prepaid GB.
- Remote device-to-device internet sharing.
- VPN/relay server or carrier zero-rating/partner integration.
- PostHog SDK integration.

## Verification
- Source files committed to GitHub.
- No Android device/emulator test has been performed here.
- No successful Gradle build is claimed yet; CI must confirm it.
- The displayed total is a sum of manually entered records, not a carrier-verified pooled balance.

## Next stages
1. Confirm CI build and fix any compile errors.
2. Add SIM/account management and dated balance history.
3. Design a consent-based remote-sharing proof of concept that clearly requires a network path on both devices.
4. Research operator partnership options separately before attempting real GB banking.
