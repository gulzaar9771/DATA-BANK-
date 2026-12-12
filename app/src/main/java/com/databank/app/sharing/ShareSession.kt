package com.databank.app.sharing

/**
 * Local safety ledger for a consent-approved sharing session.
 * This records policy and byte usage only; it does not create a network tunnel,
 * grant mobile data, or communicate with another device.
 */
enum class ShareSessionStatus {
    ACTIVE, COMPLETED, EXPIRED, REVOKED
}

data class ShareSession(
    val sessionId: String,
    val requestId: String,
    val ownerDeviceId: String,
    val approvedBytes: Long,
    val startedAt: Long,
    val expiresAt: Long,
    val transferredBytes: Long = 0L,
    val status: ShareSessionStatus = ShareSessionStatus.ACTIVE
) {
    val remainingBytes: Long
        get() = (approvedBytes - transferredBytes).coerceAtLeast(0L)
}

/**
 * Starts a bounded session only after explicit acceptance. Once accepted,
 * the request's pending-response deadline no longer blocks session startup.
 */
fun createShareSession(
    sessionId: String,
    request: ShareRequest,
    now: Long,
    sessionExpiresAt: Long
): ShareSession? {
    if (sessionId.isBlank() || request.requestId.isBlank()) return null
    if (request.status != ShareRequestStatus.ACCEPTED) return null
    if (request.senderDeviceId.isBlank()) return null
    if (request.requestedBytes <= 0L || request.createdAt < 0L) return null
    if (now < request.createdAt || now < 0L) return null
    if (sessionExpiresAt <= now) return null

    return ShareSession(
        sessionId = sessionId,
        requestId = request.requestId,
        ownerDeviceId = request.senderDeviceId,
        approvedBytes = request.requestedBytes,
        startedAt = now,
        expiresAt = sessionExpiresAt
    )
}

/** Records bytes only while active and before expiry; rejects over-limit updates. */
fun recordTransferredBytes(
    session: ShareSession,
    bytes: Long,
    now: Long
): ShareSession? {
    if (session.status != ShareSessionStatus.ACTIVE) return null
    if (session.sessionId.isBlank() || session.requestId.isBlank() || session.ownerDeviceId.isBlank()) return null
    if (session.approvedBytes <= 0L || session.transferredBytes < 0L) return null
    if (session.expiresAt <= session.startedAt || now < session.startedAt) return null
    if (session.transferredBytes > session.approvedBytes) return null

    if (now >= session.expiresAt) {
        return session.copy(status = ShareSessionStatus.EXPIRED)
    }
    if (bytes <= 0L || bytes > session.approvedBytes - session.transferredBytes) return null

    val updatedBytes = session.transferredBytes + bytes
    return session.copy(
        transferredBytes = updatedBytes,
        status = if (updatedBytes == session.approvedBytes) {
            ShareSessionStatus.COMPLETED
        } else {
            ShareSessionStatus.ACTIVE
        }
    )
}

/** Only the data-owning device can revoke its active session. */
fun revokeShareSession(session: ShareSession, actorDeviceId: String): ShareSession? {
    if (actorDeviceId.isBlank() || actorDeviceId != session.ownerDeviceId) return null
    if (session.status != ShareSessionStatus.ACTIVE) return null
    if (session.sessionId.isBlank() || session.ownerDeviceId.isBlank()) return null
    if (session.transferredBytes < 0L || session.transferredBytes > session.approvedBytes) return null
    return session.copy(status = ShareSessionStatus.REVOKED)
}
