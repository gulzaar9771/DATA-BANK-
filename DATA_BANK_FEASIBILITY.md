# DataBank feasibility boundary

## Product promise we can safely make now
DataBank can record user-entered SIM balances locally and can later coordinate a consent-based internet-sharing session between two online devices, provided both devices have a usable network path and the sender's carrier plan permits tethering/routing.

## What remote sharing means technically
A distant sender device can act as an internet gateway only while it is online and reachable. The receiving device must also reach a rendezvous/relay service through some network path. A VPN/relay architecture can route eligible traffic through the sender, but it does not eliminate the receiver's need for an initial network connection. Android VPN APIs create a tunnel; they do not create radio/network access from nothing.

## What cannot be promised
- A phone with no Wi-Fi, mobile data, Ethernet, or carrier-provided special access cannot contact DataBank to request service.
- A sender that is powered off, offline, or unreachable cannot provide live internet.
- Android permissions do not let an app rewrite an operator's prepaid balance or turn unused GB into a transferable stored balance.
- A cloud relay consumes infrastructure and bandwidth. A truly free, unlimited, production relay should not be promised.
- Carrier terms, tethering restrictions, Android background limits, battery use, and security review all apply.

## Development stages
1. **Local foundation (current):** manual SIM balance records stored on device.
2. **Device identity and consent:** pair devices, approve/revoke sharing, usage limits, expiry, and audit history. This requires an authenticated backend.
3. **Network proof of concept:** sender gateway + receiver VPN client + relay/rendezvous. Start with two devices that both have ordinary internet access; do not claim no-network operation.
4. **Carrier research:** seek written confirmation from Jio/Airtel or another operator about tethering, API access, and any sponsored/zero-rated access needed for a receiver with no data pack.
5. **True GB banking:** proceed only if an operator provides a supported balance reservation/transfer/rollover mechanism in writing.

## Security requirements before any sharing prototype
Explicit approval on the sender, explicit pairing on the receiver, strong device authentication, encrypted transport, per-session byte limits, expiry, emergency disconnect, abuse controls, and no collection of SIM PINs, OTPs, carrier passwords, or account credentials.
