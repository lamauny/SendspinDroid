package com.sendspindroid.coordinator

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.Looper
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * On API 24-25 registerDefaultNetworkCallback has no Handler overload, so the
 * coordinator registers a relay that moves each call to the main thread.
 * Only APIs that exist at API 24 are touched here: Robolectric runs the
 * API 24 framework, where the newer registration methods are missing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class ConnectionCoordinatorLegacyRegistrationTest {

    private val relay = slot<ConnectivityManager.NetworkCallback>()
    private val connectivityManager = mockk<ConnectivityManager>(relaxed = true) {
        every { registerDefaultNetworkCallback(capture(relay)) } just runs
    }
    private val context = mockk<Context>(relaxed = true) {
        every { getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
    }

    @Test
    fun `follows the default network through a main-thread relay`() = runTest {
        val coordinator = ConnectionCoordinator(
            currentServerFlow = MutableStateFlow(null),
            sendSpinStateFlow = MutableStateFlow(TransportState.Idle),
            scope = TestScope(StandardTestDispatcher(testScheduler)),
            connectAttempt = { _, _ -> false },
            context = context,
        )
        assertTrue("no registration", relay.isCaptured)

        // The framework calls the relay on its own thread; the coordinator
        // only hears of it once the main looper runs.
        val mainLooper = shadowOf(Looper.getMainLooper())
        mainLooper.idle()
        relay.captured.onAvailable(mockk<Network>(relaxed = true))
        assertFalse("relay did not post to the main looper", mainLooper.isIdle)
        mainLooper.idle()

        coordinator.close()
        verify { connectivityManager.unregisterNetworkCallback(relay.captured) }
    }
}
