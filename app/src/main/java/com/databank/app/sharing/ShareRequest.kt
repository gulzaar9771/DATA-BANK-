package com.databank.app.sharing

/**
 * Local domain model for an explicit, limited data-sharing request.
 * This is request-state logic only; it does not create a network tunnel.
 */
enum class ShareRequestStatus {
    PENDING, ACCEPTED, REJECTED, EXPIRED, REVOKED
}

enum class ShareRequestAction {
    ACCEPT, REJECT, REVOKE
}

data class ShareRequest(
    val requestId: String,
    val senderDeviceId: String,
    val receiverDeviceId: String,
    val requestedBytes: Long,
    val createdAt: Long,
    val expiresAt: Long,
    val status: ShareRequestStatus = ShareRequestStatus.PENDING
)

fun createShareRequest(
    requestId: String,
    senderDeviceId: String,
    receiverDeviceId: String,
    requestedBytes: Long,
    createdAt: Long,
    expiresAt: Long
): ShareRequest? {
    if (requestId.isBlank() || senderDeviceId.isBlank() || receiverDeviceId.isBlank()) return null
    if (senderDeviceId == receiverDeviceId || requestedBytes <= 0L) return null
    if (createdAt < 0L || expiresAt <= createdAt) return null

    return ShareRequest(
        requestId = requestId,
        senderDeviceId = senderDeviceId,
        receiverDeviceId = receiverDeviceId,
        requestedBytes = requestedBytes,
        createdAt = createdAt,
        expiresAt = expiresAt
    )
}

/**
 * Returns null for an invalid action/time. Pending requests expire at the
 * expiry boundary. An accepted request can only be revoked by its owner.
 */
fun transitionShareRequest(
    request: ShareRequest,
    action: ShareRequestAction,
    now: Long
): ShareRequest? {
    if (now < request.createdAt || now < 0L) return null

    if (request.status == ShareRequestStatus.PENDING && now >= request.expiresAt) {
        return request.copy(status = ShareRequestStatus.EXPIRED)
    }

    val nextStatus = when (request.status to action) {
        ShareRequestStatus.PENDING to ShareRequestAction.ACCEPT -> ShareRequestStatus.ACCEPTED
        ShareRequestStatus.PENDING to ShareRequestAction.REJECT -> ShareRequestStatus.REJECTED
        ShareRequestStatus.ACCEPTED to ShareRequestAction.REVOKE -> ShareRequestStatus.REVOKED
        else -> return null
    }
    return request.copy(status = nextStatus)
}
