package com.primal.studentattendancesystemv2

import android.media.AudioManager
import android.media.ToneGenerator
import android.nfc.NfcAdapter
import android.nfc.NfcManager
import android.nfc.Tag
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.primal.studentattendancesystemv2.model.ScanState
import com.primal.studentattendancesystemv2.ui.AttendanceScreen
import com.primal.studentattendancesystemv2.ui.theme.StudentAttendanceSystemV2Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.util.Log
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import com.primal.studentattendancesystemv2.data.repository.AttendanceRepository
import com.primal.studentattendancesystemv2.data.repository.MockAttendanceRepository
import com.primal.studentattendancesystemv2.model.api.ScanRequest
import kotlinx.coroutines.Job
import java.io.IOException
import java.util.UUID

class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {

    private var nfcAdapter: NfcAdapter? = null

    private var scanState by mutableStateOf<ScanState>(
        ScanState.Waiting
    )

    private val scanCooldown = 4000L

    private val toneGenerator =
        ToneGenerator(
            AudioManager.STREAM_NOTIFICATION,
            100
        )

    private val attendanceRepository: AttendanceRepository =
        MockAttendanceRepository()

    private var feedbackJob: Job? = null

    private val recentScans = mutableMapOf<String, Long>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nfcManager =
            getSystemService(NfcManager::class.java)

        nfcAdapter = nfcManager.defaultAdapter

        updateNfcStatus()

        enableEdgeToEdge()

        setContent {
            StudentAttendanceSystemV2Theme {

                AttendanceScreen(
                    scanState = scanState
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        updateNfcStatus()

        if (nfcAdapter?.isEnabled == true) {

            nfcAdapter?.enableReaderMode(
                this,
                this,
                NfcAdapter.FLAG_READER_NFC_A or
                        NfcAdapter.FLAG_READER_NFC_B or
                        NfcAdapter.FLAG_READER_NFC_F or
                        NfcAdapter.FLAG_READER_NFC_V,
                null
            )
        }
    }

    override fun onPause() {

        feedbackJob?.cancel()

        nfcAdapter?.disableReaderMode(this)

        super.onPause()
    }

    override fun onTagDiscovered(tag: Tag) {

        val cardId = tag.id?.toHexString().orEmpty()

        runOnUiThread {

            if (!lifecycle.currentState.isAtLeast(
                    Lifecycle.State.RESUMED
                )
            ) {
                return@runOnUiThread
            }

            // NFC read failure
            if (cardId.isBlank()) {

                scanState = ScanState.Error(
                    "Nepodarilo sa načítať identifikátor karty"
                )

                playErrorSound()
                vibrateError()

                resetFeedback()

                return@runOnUiThread
            }

            val currentTime =
                SystemClock.elapsedRealtime()

            // Remove expired cooldown entries
            recentScans.entries.removeAll {
                currentTime - it.value >= scanCooldown
            }

            // Ignore duplicate scans
            if (recentScans.containsKey(cardId)) {
                return@runOnUiThread
            }

            recentScans[cardId] = currentTime

            // Local NFC feedback
            scanState = ScanState.Success(cardId)

            playSuccessSound()
            vibrateSuccess()

            resetFeedback()

            // Send NFC scan independently
            sendScanToServer(cardId)
        }
    }

    private fun updateNfcStatus() {

        scanState = when {

            nfcAdapter == null ->
                ScanState.NfcUnsupported

            nfcAdapter?.isEnabled == false ->
                ScanState.NfcDisabled

            else ->
                ScanState.Waiting
        }
    }

    private fun playSuccessSound() {

        toneGenerator.startTone(
            ToneGenerator.TONE_PROP_ACK,
            200
        )
    }

    private fun playErrorSound() {

        toneGenerator.startTone(
            ToneGenerator.TONE_PROP_NACK,
            400
        )
    }

    @Suppress("DEPRECATION")
    private fun vibrateSuccess() {

        val vibrator = getVibrator()

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    150,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )

        } else {

            vibrator.vibrate(150L)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateError() {

        val vibrator = getVibrator()

        if (!vibrator.hasVibrator()) return

        val pattern = longArrayOf(
            0,
            200,
            100,
            200
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                VibrationEffect.createWaveform(
                    pattern,
                    -1
                )
            )

        } else {

            vibrator.vibrate(
                pattern,
                -1
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator {

        return if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        ) {

            val vibratorManager =
                getSystemService(VibratorManager::class.java)

            vibratorManager.defaultVibrator

        } else {

            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    private fun sendScanToServer(cardId: String) {

        val request = ScanRequest(
            cardUid = cardId,
            scanId = UUID.randomUUID().toString()
        )

        lifecycleScope.launch {

            try {

                val success =
                    attendanceRepository.sendScan(request)

                if (success) {

                    Log.d(
                        "ATTENDANCE_API",
                        "Scan successfully submitted"
                    )

                } else {

                    Log.w(
                        "ATTENDANCE_API",
                        "Server rejected the request"
                    )
                }

            } catch (e: IOException) {

                Log.e(
                    "ATTENDANCE_API",
                    "Network communication failed",
                    e
                )
            }
        }
    }

    private fun resetFeedback() {

        feedbackJob?.cancel()

        feedbackJob = lifecycleScope.launch {

            delay(1500)

            updateNfcStatus()
        }
    }

    private fun ByteArray.toHexString(): String {

        return joinToString("") {
            "%02X".format(
                it.toInt() and 0xFF
            )
        }
    }

    override fun onDestroy() {

        toneGenerator.release()

        super.onDestroy()
    }
}