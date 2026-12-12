package com.databank.app.sharing

/**
 * Local safety ledger for a consent-approved sharing session.
 *
 * This records policy and byte usage only. It does not create a network tunnel,
 * grant mobile data, or communicate with another device.
 */
enum class ShareSessionStatus {
    ACTIVE,
    COMPLETED,
    EXPIRED,
    REVOKED
}

data class ShareSession(
    val sessionId: String,
    val requestId: String,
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
 * Starts a bounded session only after the sender has accepted a valid request.
 * The session expiry is independent of the request's approval deadline.
 */
fun createShareSession(
    sessionId: String,
    request: ShareRequest,
    now: Long,
    sessionExpiresAt: Long
): ShareSession? {
    if (sessionId.isBlank() || request.requestId.isBlank()) return null
    if (request.status != ShareRequestStatus.ACCEPTED) return null
    if (request.requestedBytes <= 0L || request.createdAt < 0L) return null
    if (now < request.createdAt || now >= request.expiresAt) return null
    if (sessionExpiresAt <= now) return null

    return ShareSession(
        sessionId = sessionId,
        requestId = request.requestId,
        approvedBytes = request.requestedBytes,
        startedAt = now,
        expiresAt = sessionExpiresAt
    )
}

/**
 * Records bytes only while the session is active and before its expiry.
 * Over-limit, zero, negative, and invalid accounting updates are rejected.
 */
fun recordTransferredBytes(
    session: ShareSession,
    bytes: Long,
    now: Long
): ShareSession? {
    if (session.status != ShareSessionStatus.ACTIVE) return null
    if (session.approvedBytes <= 0L || session.transferredBytes < 0L) return null
    if (session.transferredBytes > session.approvedBytes || now < session.startedAt) return null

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

/** Revocation is immediate and terminal; an inactive session cannot be revoked again. */
fun revokeShareSession(session: ShareSession): ShareSession? {
    if (session.status != ShareSessionStatus.ACTIVE) return null
    return session.copy(status = ShareSessionStatus.REVOKED)
}
