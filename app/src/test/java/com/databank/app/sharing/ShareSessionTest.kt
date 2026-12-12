package com.databank.app.sharing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareSessionTest {
    private fun acceptedRequest(expiresAt: Long = 5_000L): ShareRequest {
        val pending = createShareRequest(
            requestId = "request-1",
            senderDeviceId = "sender",
            receiverDeviceId = "receiver",
            requestedBytes = 1_000L,
            createdAt = 100L,
            expiresAt = expiresAt
        )!!
        return transitionShareRequest(
            pending, ShareRequestAction.ACCEPT, "receiver", 200L
        )!!
    }

    private fun session(expiresAt: Long = 2_000L) =
        createShareSession(
            sessionId = "session-1",
            request = acceptedRequest(),
            now = 300L,
            sessionExpiresAt = expiresAt
        )!!

    @Test fun onlyAcceptedRequestsCanStartASession() {
        val pending = createShareRequest("r", "a", "b", 100L, 10L, 500L)!!
        assertNull(createShareSession("s", pending, 20L, 1_000L))
    }

    @Test fun acceptedRequestCanStartSessionAfterItsPendingDeadline() {
        val accepted = acceptedRequest(expiresAt = 500L)
        val started = createShareSession("s", accepted, 700L, 2_000L)
        assertEquals(700L, started?.startedAt)
    }

    @Test fun rejectsInvalidSessionWindow() {
        assertNull(createShareSession(" ", acceptedRequest(), 300L, 2_000L))
        assertNull(createShareSession("s", acceptedRequest(), 300L, 300L))
        assertNull(createShareSession("s", acceptedRequest(), 99L, 2_000L))
    }

    @Test fun accountsBytesWithoutExceedingApprovedLimit() {
        val updated = recordTransferredBytes(session(), 400L, 500L)!!
        assertEquals(400L, updated.transferredBytes)
        assertEquals(600L, updated.remainingBytes)
        assertEquals(ShareSessionStatus.ACTIVE, updated.status)
        assertNull(recordTransferredBytes(updated, 601L, 600L))
    }

    @Test fun reachingApprovedLimitCompletesSession() {
        val completed = recordTransferredBytes(session(), 1_000L, 500L)!!
        assertEquals(ShareSessionStatus.COMPLETED, completed.status)
        assertEquals(0L, completed.remainingBytes)
        assertNull(recordTransferredBytes(completed, 1L, 600L))
    }

    @Test fun expiryBoundaryStopsFurtherAccounting() {
        val expired = recordTransferredBytes(session(expiresAt = 1_000L), 10L, 1_000L)!!
        assertEquals(ShareSessionStatus.EXPIRED, expired.status)
        assertEquals(0L, expired.transferredBytes)
        assertNull(recordTransferredBytes(expired, 1L, 1_001L))
    }

    @Test fun onlyDataOwnerCanRevokeAnActiveSessionImmediately() {
        val active = session()
        assertNull(revokeShareSession(active, "receiver"))
        assertNull(revokeShareSession(active, "unknown-device"))
        val revoked = revokeShareSession(active, "sender")!!
        assertEquals(ShareSessionStatus.REVOKED, revoked.status)
        assertNull(recordTransferredBytes(revoked, 1L, 400L))
        assertNull(revokeShareSession(revoked, "sender"))
    }

    @Test fun rejectsZeroAndNegativeAccountingUpdates() {
        assertNull(recordTransferredBytes(session(), 0L, 400L))
        assertNull(recordTransferredBytes(session(), -1L, 400L))
    }
}
