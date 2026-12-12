package com.databank.app.sharing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareRequestTest {
    private fun request(expiresAt: Long = 10_000L) = createShareRequest(
        requestId = "request-1",
        senderDeviceId = "device-sender",
        receiverDeviceId = "device-receiver",
        requestedBytes = 500_000_000L,
        createdAt = 1_000L,
        expiresAt = expiresAt
    )!!

    @Test fun createsValidPendingRequest() {
        assertEquals(ShareRequestStatus.PENDING, request().status)
    }

    @Test fun rejectsInvalidOrSameDeviceRequest() {
        assertNull(createShareRequest("id", "same", "same", 10L, 1L, 2L))
        assertNull(createShareRequest("id", "a", "b", 0L, 1L, 2L))
        assertNull(createShareRequest("id", "a", "b", 10L, 2L, 2L))
    }

    @Test fun receiverCanAcceptPendingRequest() {
        val updated = transitionShareRequest(
            request(), ShareRequestAction.ACCEPT, "device-receiver", 2_000L
        )
        assertEquals(ShareRequestStatus.ACCEPTED, updated?.status)
    }

    @Test fun senderCannotAcceptOrRejectItsOwnRequest() {
        assertNull(transitionShareRequest(
            request(), ShareRequestAction.ACCEPT, "device-sender", 2_000L
        ))
        assertNull(transitionShareRequest(
            request(), ShareRequestAction.REJECT, "device-sender", 2_000L
        ))
    }

    @Test fun unrelatedDeviceCannotChangeRequest() {
        assertNull(transitionShareRequest(
            request(), ShareRequestAction.ACCEPT, "unknown-device", 2_000L
        ))
    }

    @Test fun pendingRequestExpiresAtBoundary() {
        val updated = transitionShareRequest(
            request(), ShareRequestAction.ACCEPT, "device-receiver", 10_000L
        )
        assertEquals(ShareRequestStatus.EXPIRED, updated?.status)
    }

    @Test fun onlySenderCanRevokeAcceptedRequest() {
        val accepted = transitionShareRequest(
            request(), ShareRequestAction.ACCEPT, "device-receiver", 2_000L
        )!!
        assertNull(transitionShareRequest(
            accepted, ShareRequestAction.REVOKE, "device-receiver", 3_000L
        ))
        val revoked = transitionShareRequest(
            accepted, ShareRequestAction.REVOKE, "device-sender", 3_000L
        )
        assertEquals(ShareRequestStatus.REVOKED, revoked?.status)
    }

    @Test fun terminalStateCannotBeChangedAgain() {
        val rejected = transitionShareRequest(
            request(), ShareRequestAction.REJECT, "device-receiver", 2_000L
        )!!
        assertNull(transitionShareRequest(
            rejected, ShareRequestAction.ACCEPT, "device-receiver", 3_000L
        ))
    }
}
