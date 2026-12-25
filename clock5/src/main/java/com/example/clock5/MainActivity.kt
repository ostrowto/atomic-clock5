package com.example.clock5

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.sin

// Display modes
enum class ClockMode {
    STANDARD, // Standard view with seconds and sub-second milliseconds
    BLOCK     // High-visibility block view: 50% hours, 50% minutes, zero distractions
}

// 4 Virtual Screen Touch Quadrants
enum class ScreenQuadrant {
    NONE,
    TOP_LEFT,     // Lock Screen / Unlock Screen
    TOP_RIGHT,    // Next Color Theme
    BOTTOM_LEFT,  // Block Mode Toggle
    BOTTOM_RIGHT  // Brightness Bar & Hold-to-Dim/Brighten
}

// 6 Selectable Color Theme Profiles
enum class ColorTheme(
    val label: String,
    val background: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val subsecondText: Color,
    val mutedText: Color,
    val isOutlineStyle: Boolean = false,
    val outlineColor: Color = Color.Black,
    val fillColor: Color = Color.Transparent
) {
    NEON_GREEN(
        label = "NEON GREEN",
        background = Color(0xFF000000),
        primaryText = Color(0xFF00FF66),
        secondaryText = Color(0xFF00B347),
        subsecondText = Color(0xFF00FF66),
        mutedText = Color(0xFF388E3C)
    ),
    CYBERPUNK_CYAN(
        label = "CYBERPUNK CYAN",
        background = Color(0xFF000000),
        primaryText = Color(0xFF00E5FF),
        secondaryText = Color(0xFF00B4D8),
        subsecondText = Color(0xFF00E5FF),
        mutedText = Color(0xFF0077B6)
    ),
    AMBER_GOLD(
        label = "AMBER GOLD",
        background = Color(0xFF000000),
        primaryText = Color(0xFFFFB300),
        secondaryText = Color(0xFFFF8F00),
        subsecondText = Color(0xFFFFB300),
        mutedText = Color(0xFFFF6F00)
    ),
    STEALTH_RED(
        label = "STEALTH RED",
        background = Color(0xFF000000),
        primaryText = Color(0xFFFF1744),
        secondaryText = Color(0xFFD50000),
        subsecondText = Color(0xFFFF1744),
        mutedText = Color(0xFF8B0000)
    ),
    INVERTED_GREEN(
        label = "INVERTED GREEN",
        background = Color(0xFF00FF66),
        primaryText = Color(0xFF000000),
        secondaryText = Color(0xFF142918),
        subsecondText = Color(0xFF000000),
        mutedText = Color(0xFF234C2B)
    ),
    DARK_GREY_OUTLINE(
        label = "DARK GREY OUTLINE",
        background = Color(0xFF1C1E22),
        primaryText = Color(0xFFD8DCE3),
        secondaryText = Color(0xFFA6ABB5),
        subsecondText = Color(0xFFD8DCE3),
        mutedText = Color(0xFF6B7280),
        isOutlineStyle = true,
        outlineColor = Color(0xFF000000),
        fillColor = Color(0xFFD8DCE3)
    )
}

val ImpactHeavyFont = FontFamily(Typeface.create("sans-serif-black", Typeface.BOLD))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        enableEdgeToEdge()
        setContent {
            Clock5App()
        }
    }
}

fun hideSystemBars(activity: Activity) {
    val window = activity.window
    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
    insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    insetsController.hide(WindowInsetsCompat.Type.systemBars())
}

// Google Atomic Clock NTP Time Provider
object NtpTimeProvider {
    @Volatile
    var timeOffsetMillis: Long = 0L
    @Volatile
    var isSynchronized: Boolean = false

    fun getCurrentAtomicTimeMillis(): Long {
        return System.currentTimeMillis() + timeOffsetMillis
    }

    suspend fun syncWithAtomicClock() = withContext(Dispatchers.IO) {
        val ntpServers = listOf("time.google.com", "time.cloudflare.com", "pool.ntp.org")
        for (server in ntpServers) {
            try {
                val address = InetAddress.getByName(server)
                val buffer = ByteArray(48)
                buffer[0] = 0b00100011.toByte()

                val socket = DatagramSocket()
                socket.soTimeout = 3000
                val requestTime = System.currentTimeMillis()

                val requestPacket = DatagramPacket(buffer, buffer.size, address, 123)
                socket.send(requestPacket)

                val responsePacket = DatagramPacket(buffer, buffer.size)
                socket.receive(responsePacket)
                val responseTime = System.currentTimeMillis()
                socket.close()

                val secondsSince1900 = (buffer[40].toLong() and 0xFF shl 24) or
                        (buffer[41].toLong() and 0xFF shl 16) or
                        (buffer[42].toLong() and 0xFF shl 8) or
                        (buffer[43].toLong() and 0xFF)

                val fraction = (buffer[44].toLong() and 0xFF shl 24) or
                        (buffer[45].toLong() and 0xFF shl 16) or
                        (buffer[46].toLong() and 0xFF shl 8) or
                        (buffer[47].toLong() and 0xFF)

                val secondsSince1970 = secondsSince1900 - 2208988800L
                val fractionMillis = (fraction * 1000L) shr 32
                val serverTime = (secondsSince1970 * 1000L) + fractionMillis

                val roundTrip = responseTime - requestTime
                val atomicTime = serverTime + (roundTrip / 2)
                timeOffsetMillis = atomicTime - responseTime
                isSynchronized = true
                return@withContext
            } catch (_: Exception) {}
        }

        try {
            val url = URL("https://www.google.com")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "HEAD"
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            val date = conn.date
            conn.disconnect()
            if (date > 0) {
                timeOffsetMillis = date - System.currentTimeMillis()
                isSynchronized = true
            }
        } catch (_: Exception) {}
    }
}

// Synthesizer for Hourly Chimes & Action Feedback
object ChimePlayer {
    fun playHourlyChime(isNoonOrMidnight: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (isNoonOrMidnight) {
                    playSineTone(523.25, 220, 0.45)
                    delay(120)
                    playSineTone(659.25, 260, 0.50)
                    delay(130)
                    playSineTone(783.99, 580, 0.55)
                } else {
                    playSineTone(528.0, 480, 0.45)
                }
            } catch (_: Exception) {}
        }
    }

    private fun playSineTone(freq: Double, durationMs: Int, peakGain: Double) {
        val sampleRate = 44100
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            val envelope = (1.0 - progress) * (1.0 - Math.exp(-progress * 25.0))
            val rawSine = sin(2.0 * Math.PI * freq * t)
            buffer[i] = (rawSine * Short.MAX_VALUE * peakGain * envelope).toInt().toShort()
        }
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        Thread.sleep(durationMs.toLong() + 15)
        audioTrack.stop()
        audioTrack.release()
    }
}

// Retained Voice Commander structure (dormant)
class ActiveSessionVoiceCommander(
    private val context: Context,
    private val onCommandRecognized: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    var isSessionActive = false
        private set

    fun stopSession() {
        isSessionActive = false
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
    }
}

// Stylized Text Composable with Outline Support
@Composable
fun StylizedClockText(
    text: String,
    fontSize: TextUnit,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    theme: ColorTheme,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    isSecondary: Boolean = false,
    isSubsecond: Boolean = false
) {
    val baseColor = when {
        isSubsecond -> theme.subsecondText
        isSecondary -> theme.secondaryText
        else -> theme.primaryText
    }

    if (theme.isOutlineStyle) {
        val strokeWidth = (fontSize.value * 0.08f).coerceIn(2.5f, 16f)
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            Text(
                text = text,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                textAlign = textAlign,
                maxLines = 1,
                softWrap = false,
                style = LocalTextStyle.current.copy(
                    drawStyle = Stroke(
                        width = strokeWidth,
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    ),
                    color = theme.outlineColor
                )
            )
            Text(
                text = text,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                textAlign = textAlign,
                maxLines = 1,
                softWrap = false,
                color = if (isSubsecond) theme.subsecondText else if (isSecondary) theme.secondaryText else theme.fillColor
            )
        }
    } else {
        Text(
            text = text,
            fontSize = fontSize,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            color = baseColor,
            modifier = modifier
        )
    }
}

@Composable
fun Clock5App() {
    val context = LocalContext.current
    val activity = context as? Activity
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("clock5_prefs", Context.MODE_PRIVATE) }

    // Battery Status Tracking & Safe Discharge Protection
    var batteryLevel by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                intent?.let {
                    val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    if (level >= 0 && scale > 0) {
                        batteryLevel = (level * 100) / scale
                    }
                    val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL)
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyIntent = context.registerReceiver(receiver, filter)
        stickyIntent?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) {
                batteryLevel = (level * 100) / scale
            }
            val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL)
        }
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}
        }
    }

    val isCriticalBattery = !isCharging && batteryLevel <= 10

    // Keep screen on continuously UNTIL battery reaches critical 10% on battery
    DisposableEffect(view, isCriticalBattery) {
        view.keepScreenOn = !isCriticalBattery
        if (isCriticalBattery) {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            view.keepScreenOn = false
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(activity) {
        delay(2000)
        activity?.let { hideSystemBars(it) }
    }

    val themes = remember { ColorTheme.values() }

    // State Preservation Across Orientation Changes & App Restarts
    val initialModeName = prefs.getString("clock_mode", ClockMode.STANDARD.name) ?: ClockMode.STANDARD.name
    val initialMode = try { ClockMode.valueOf(initialModeName) } catch (_: Exception) { ClockMode.STANDARD }
    var currentMode by rememberSaveable { mutableStateOf(initialMode) }

    val initialThemeIdx = prefs.getInt("theme_idx", 0).coerceIn(0, themes.size - 1)
    var currentThemeIdx by rememberSaveable { mutableIntStateOf(initialThemeIdx) }
    val activeTheme = themes[currentThemeIdx % themes.size]

    val initialChime = prefs.getBoolean("chime_enabled", true)
    var isChimeEnabled by rememberSaveable { mutableStateOf(initialChime) }
    var lastChimeHour by remember { mutableIntStateOf(-1) }

    // Lock Screen State (Top-Left Quadrant Toggle)
    var isScreenLocked by rememberSaveable { mutableStateOf(false) }

    // Active Highlighted Quadrant for 0.5s visual feedback
    var activeQuadrantHighlight by remember { mutableStateOf(ScreenQuadrant.NONE) }
    var quadrantActionText by remember { mutableStateOf<String?>(null) }

    // Screen Brightness State (Persisted)
    var currentBrightness by rememberSaveable {
        mutableFloatStateOf(prefs.getFloat("screen_brightness", 0.85f).coerceIn(0.01f, 1.0f))
    }

    // Min / Max Border Flash State
    var borderFlashColor by remember { mutableStateOf<Color?>(null) }
    var flashNotificationText by remember { mutableStateOf<String?>(null) }
    var lastFlashTimestamp by remember { mutableLongStateOf(0L) }

    // Function to apply brightness to window
    val applyBrightness: (Float) -> Unit = { brightnessVal ->
        val safeVal = brightnessVal.coerceIn(0.01f, 1.0f)
        currentBrightness = safeVal
        prefs.edit().putFloat("screen_brightness", safeVal).apply()
        if (isCharging) {
            activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = safeVal
                win.attributes = lp
            }
        }
    }

    LaunchedEffect(Unit) {
        applyBrightness(currentBrightness)
    }

    val triggerMinFlash: () -> Unit = {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFlashTimestamp > 700L) {
            lastFlashTimestamp = now
            borderFlashColor = Color(0xFF00E5FF) // Neon Cyan Border Flash
            flashNotificationText = "🌙 MINIMUM BRIGHTNESS (1%)"
            scope.launch {
                delay(1000)
                if (flashNotificationText == "🌙 MINIMUM BRIGHTNESS (1%)") {
                    borderFlashColor = null
                    flashNotificationText = null
                }
            }
        }
    }

    val triggerMaxFlash: () -> Unit = {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFlashTimestamp > 700L) {
            lastFlashTimestamp = now
            borderFlashColor = Color(0xFFFFD54F) // Gold Border Flash
            flashNotificationText = "☀️ MAXIMUM BRIGHTNESS (100%)"
            scope.launch {
                delay(1000)
                if (flashNotificationText == "☀️ MAXIMUM BRIGHTNESS (100%)") {
                    borderFlashColor = null
                    flashNotificationText = null
                }
            }
        }
    }

    // Persist Mode Changes
    LaunchedEffect(currentMode) {
        prefs.edit().putString("clock_mode", currentMode.name).apply()
    }

    // Persist Theme Changes
    LaunchedEffect(currentThemeIdx) {
        prefs.edit().putInt("theme_idx", currentThemeIdx % themes.size).apply()
    }

    // Persist Chime Setting Changes
    LaunchedEffect(isChimeEnabled) {
        prefs.edit().putBoolean("chime_enabled", isChimeEnabled).apply()
    }

    // Brightness Slider Visibility & 5-Second Auto-Hide Mechanism
    var showBrightnessSliderBar by remember { mutableStateOf(false) }
    var sliderAutoHideEpoch by remember { mutableIntStateOf(0) }
    var isHoldingToDim by remember { mutableStateOf(false) }
    var rampDimmingDownwards by remember { mutableStateOf(true) }

    // 5-Second Inactivity Countdown: Hides brightness bar 5s after touch release
    LaunchedEffect(showBrightnessSliderBar, sliderAutoHideEpoch) {
        if (showBrightnessSliderBar && !isHoldingToDim) {
            delay(5000)
            showBrightnessSliderBar = false
        }
    }

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            NtpTimeProvider.syncWithAtomicClock()
            delay(60000)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = NtpTimeProvider.getCurrentAtomicTimeMillis()
            delay(100)
        }
    }

    val localZone = ZoneId.systemDefault()
    val localZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(currentTimeMillis), localZone)

    val currentHourInt = localZdt.hour
    val currentMinuteInt = localZdt.minute
    val currentSecondInt = localZdt.second

    // Eco Brightness on Battery:
    // - On charger (isCharging): user-selected brightness (currentBrightness, e.g. 85%)
    // - On battery: 28% in daytime (07:00-20:00) for sharp readability on PLS LCD with very low draw;
    //               12% at night (20:00-07:00) for gentle, discrete night timekeeping
    val isNightHour = currentHourInt >= 20 || currentHourInt < 7
    val effectiveBrightness = remember(isCharging, currentBrightness, isNightHour) {
        if (isCharging) {
            currentBrightness
        } else {
            if (isNightHour) 0.12f else 0.28f
        }
    }

    LaunchedEffect(effectiveBrightness) {
        activity?.window?.let { win ->
            val lp = win.attributes
            lp.screenBrightness = effectiveBrightness
            win.attributes = lp
        }
    }

    val batteryBadgeText = when {
        isCriticalBattery -> "[BAT $batteryLevel% PODŁĄCZ]"
        isCharging -> "[PWR $batteryLevel%]"
        else -> "[BAT $batteryLevel% • EKO ${if (isNightHour) "12%" else "28%"}]"
    }
    val batteryBadgeColor = if (isCriticalBattery) Color(0xFFFF1744) else activeTheme.mutedText

    // Hourly Chime Event Detector (Trigger at XX:00:00)
    LaunchedEffect(currentHourInt, currentMinuteInt, currentSecondInt, isChimeEnabled) {
        if (isChimeEnabled && currentMinuteInt == 0 && currentSecondInt == 0) {
            if (lastChimeHour != currentHourInt) {
                lastChimeHour = currentHourInt
                val isNoonOrMidnight = (currentHourInt == 12 || currentHourInt == 0)
                ChimePlayer.playHourlyChime(isNoonOrMidnight)
            }
        }
    }

    val hourStr = localZdt.format(DateTimeFormatter.ofPattern("HH"))
    val minuteStr = localZdt.format(DateTimeFormatter.ofPattern("mm"))
    val secondStr = localZdt.format(DateTimeFormatter.ofPattern("ss"))

    val isColonVisible = (currentTimeMillis / 1000) % 2 == 0L

    val currentYear = localZdt.year
    val currentMonth = localZdt.monthValue
    val currentDay = localZdt.dayOfMonth

    // Multi-language Calendar & Bundesländer config (auto-detect + manual menu override)
    var calendarConfig by remember { mutableStateOf(MultiCalendarHelper.loadConfig(prefs)) }
    var showCalendarDialog by remember { mutableStateOf(false) }

    val runAutoCalendarDetect: () -> Unit = {
        scope.launch {
            val offline = MultiCalendarHelper.detectOfflineConfig()
            calendarConfig = offline
            MultiCalendarHelper.saveConfig(prefs, offline)
            val detected = withContext(Dispatchers.IO) {
                try {
                    val conn = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 4000
                        readTimeout = 4000
                        setRequestProperty("User-Agent", "Clock5-Android/1.1")
                    }
                    try {
                        if (conn.responseCode in 200..299) {
                            val raw = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(raw)
                            if (json.optBoolean("success", false)) {
                                MultiCalendarHelper.configFromLocation(
                                    countryCode = json.optString("country_code"),
                                    regionName = json.optString("region"),
                                    regionCode = json.optString("region_code")
                                )
                            } else null
                        } else null
                    } finally {
                        conn.disconnect()
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (detected != null && calendarConfig.isAuto) {
                calendarConfig = detected
                MultiCalendarHelper.saveConfig(prefs, detected)
                prefs.edit().putLong("cal_last_ip_check_ms", System.currentTimeMillis()).apply()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (calendarConfig.isAuto) {
            val lastCheck = prefs.getLong("cal_last_ip_check_ms", 0L)
            if (System.currentTimeMillis() - lastCheck > 24L * 60L * 60L * 1000L) {
                runAutoCalendarDetect()
            }
        }
    }

    val activeLocale = remember(calendarConfig.lang, calendarConfig.enRegion) {
        calendarConfig.locale()
    }
    val dayOfWeekName = remember(localZdt.dayOfWeek, activeLocale) {
        localZdt.format(DateTimeFormatter.ofPattern("EEEE", activeLocale))
            .replaceFirstChar { it.uppercase(activeLocale) }
    }
    val monthName = remember(currentMonth, activeLocale) {
        localZdt.format(DateTimeFormatter.ofPattern("MMMM", activeLocale))
    }

    val dateFormatter = remember(activeLocale, calendarConfig.lang) {
        val pattern = when (calendarConfig.lang) {
            CalendarLang.DE -> "EEEE, d. MMMM yyyy"
            CalendarLang.EN -> "EEEE, MMMM d, yyyy"
            CalendarLang.PL -> "EEEE, d MMMM yyyy"
        }
        DateTimeFormatter.ofPattern(pattern, activeLocale)
    }
    val dateString = localZdt.format(dateFormatter).replaceFirstChar { it.uppercase(activeLocale) }
    val zoneOffset = localZdt.format(DateTimeFormatter.ofPattern("zzz (O)"))

    val holidayText = remember(currentYear, currentMonth, currentDay, calendarConfig) {
        MultiCalendarHelper.getHoliday(currentYear, currentMonth, currentDay, calendarConfig)
    }
    val nameDaysText = remember(currentMonth, currentDay, calendarConfig) {
        MultiCalendarHelper.getNameDays(currentMonth, currentDay, calendarConfig)
    }
    val fullCalendarInfoText = remember(currentYear, currentMonth, currentDay, calendarConfig) {
        MultiCalendarHelper.getInfoText(currentYear, currentMonth, currentDay, calendarConfig)
    }

    // Landscape Mode Cycle:
    // 00..24s: Full Date ("Niedziela, 29 listopada 2026")
    // 25..29s (5s): NameDays & Holidays ("Imieniny: Błażeja, Saturnina")
    // 30..54s: Full Date (switches back on half-minute mark)
    // 55..59s (5s): NameDays & Holidays
    val isLandscapeNameDaysCycle = (currentSecondInt in 25..29) || (currentSecondInt in 55..59)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(activeTheme.background)
            .border(
                width = if (borderFlashColor != null) 6.dp else 0.dp,
                color = borderFlashColor ?: Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .safeDrawingPadding()
            .pointerInput(isScreenLocked) {
                detectTapGestures(
                    onPress = { offset ->
                        val isRight = offset.x >= (size.width / 2f)
                        val isBottom = offset.y >= (size.height / 2f)

                        if (!isScreenLocked && isRight && isBottom) {
                            // Touch within Bottom-Right Quadrant:
                            showBrightnessSliderBar = true
                            sliderAutoHideEpoch++

                            var isFingerHeld = true
                            val holdJob = scope.launch {
                                delay(450) // Must hold continuously for 450ms before smooth ramp starts
                                if (!isFingerHeld) return@launch
                                isHoldingToDim = true

                                while (isFingerHeld && isActive) {
                                    delay(42) // Smooth 24 fps ramp
                                    var b = currentBrightness
                                    if (rampDimmingDownwards) {
                                        b -= 0.02f
                                        if (b <= 0.01f) {
                                            b = 0.01f
                                            rampDimmingDownwards = false
                                            triggerMinFlash()
                                            delay(450)
                                        }
                                    } else {
                                        b += 0.02f
                                        if (b >= 1.0f) {
                                            b = 1.0f
                                            rampDimmingDownwards = true
                                            triggerMaxFlash()
                                            delay(450)
                                        }
                                    }
                                    applyBrightness(b)
                                }
                            }

                            try {
                                tryAwaitRelease()
                            } finally {
                                // Strictly cancelled as soon as finger lifts
                                isFingerHeld = false
                                holdJob.cancel()
                                isHoldingToDim = false
                                sliderAutoHideEpoch++ // Start 5s countdown on release
                            }
                        } else {
                            tryAwaitRelease()
                        }
                    },
                    onTap = { offset ->
                        val isLeft = offset.x < (size.width / 2f)
                        val isTop = offset.y < (size.height / 2f)

                        if (isLeft && isTop) {
                            // ==========================================
                            // 1. TOP-LEFT: Lock Screen / Unlock Screen
                            // ==========================================
                            isScreenLocked = !isScreenLocked
                            activeQuadrantHighlight = ScreenQuadrant.TOP_LEFT
                            quadrantActionText = if (isScreenLocked) "🔒 LOCK SCREEN" else "🔓 UNLOCK SCREEN"
                            scope.launch {
                                delay(500)
                                if (activeQuadrantHighlight == ScreenQuadrant.TOP_LEFT) {
                                    activeQuadrantHighlight = ScreenQuadrant.NONE
                                    quadrantActionText = null
                                }
                            }
                        } else if (isScreenLocked) {
                            // Screen is locked: Flash Top-Left hint to inform user
                            activeQuadrantHighlight = ScreenQuadrant.TOP_LEFT
                            quadrantActionText = "🔒 SCREEN LOCKED"
                            scope.launch {
                                delay(500)
                                if (activeQuadrantHighlight == ScreenQuadrant.TOP_LEFT) {
                                    activeQuadrantHighlight = ScreenQuadrant.NONE
                                    quadrantActionText = null
                                }
                            }
                        } else if (!isLeft && isTop) {
                            // ==========================================
                            // 2. TOP-RIGHT: Next Color Theme
                            // ==========================================
                            currentThemeIdx = (currentThemeIdx + 1) % themes.size
                            activeQuadrantHighlight = ScreenQuadrant.TOP_RIGHT
                            quadrantActionText = "🎨 NEXT COLOR"
                            scope.launch {
                                delay(500)
                                if (activeQuadrantHighlight == ScreenQuadrant.TOP_RIGHT) {
                                    activeQuadrantHighlight = ScreenQuadrant.NONE
                                    quadrantActionText = null
                                }
                            }
                        } else if (isLeft) {
                            // ==========================================
                            // 3. BOTTOM-LEFT: Block Mode Toggle
                            // ==========================================
                            currentMode = if (currentMode == ClockMode.STANDARD) ClockMode.BLOCK else ClockMode.STANDARD
                            activeQuadrantHighlight = ScreenQuadrant.BOTTOM_LEFT
                            quadrantActionText = if (currentMode == ClockMode.BLOCK) "⚡ BLOCK MODE" else "⚡ STANDARD MODE"
                            scope.launch {
                                delay(500)
                                if (activeQuadrantHighlight == ScreenQuadrant.BOTTOM_LEFT) {
                                    activeQuadrantHighlight = ScreenQuadrant.NONE
                                    quadrantActionText = null
                                }
                            }
                        } else {
                            // ==========================================
                            // 4. BOTTOM-RIGHT: Brightness Bar Activation
                            // ==========================================
                            showBrightnessSliderBar = true
                            sliderAutoHideEpoch++
                            activeQuadrantHighlight = ScreenQuadrant.BOTTOM_RIGHT
                            quadrantActionText = if (isCharging) {
                                "BRIGHTNESS: ${(currentBrightness * 100).toInt()}%"
                            } else {
                                "EKO: ${(effectiveBrightness * 100).toInt()}% (${if (isNightHour) "NOC" else "DZIEŃ"})"
                            }
                            scope.launch {
                                delay(500)
                                if (activeQuadrantHighlight == ScreenQuadrant.BOTTOM_RIGHT) {
                                    activeQuadrantHighlight = ScreenQuadrant.NONE
                                    quadrantActionText = null
                                }
                            }
                        }
                    }
                )
            }
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight
        val isLandscape = containerWidth > containerHeight

        if (currentMode == ClockMode.BLOCK) {
            // ==========================================
            // TRYB BLOKOWY (BLOCK MODE)
            // ==========================================
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val digitSize = minOf(containerWidth.value / 2.95f, containerHeight.value / 1.18f).sp

                    // Left Half: Hour (HH)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        StylizedClockText(
                            text = hourStr,
                            fontSize = digitSize,
                            fontFamily = ImpactHeavyFont,
                            fontWeight = FontWeight.Black,
                            theme = activeTheme,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Right Half: Minute (mm)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        StylizedClockText(
                            text = minuteStr,
                            fontSize = digitSize,
                            fontFamily = ImpactHeavyFont,
                            fontWeight = FontWeight.Black,
                            theme = activeTheme,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val digitSize = minOf(containerWidth.value / 1.45f, containerHeight.value / 2.35f).sp

                    // Top Half: Hour (HH)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        StylizedClockText(
                            text = hourStr,
                            fontSize = digitSize,
                            fontFamily = ImpactHeavyFont,
                            fontWeight = FontWeight.Black,
                            theme = activeTheme,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Bottom Half: Minute (mm)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        StylizedClockText(
                            text = minuteStr,
                            fontSize = digitSize,
                            fontFamily = ImpactHeavyFont,
                            fontWeight = FontWeight.Black,
                            theme = activeTheme,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // ==========================================
            // TRYB STANDARDOWY (STANDARD ELEGANT MODE)
            // ==========================================
            val mainDigitSize = if (isLandscape) {
                minOf(containerWidth.value / 3.52f, containerHeight.value / 1.60f).sp
            } else {
                (containerWidth.value / 3.52f).sp
            }

            val secondDigitSize = (mainDigitSize.value * 0.48f).sp

            // Hourly Footer Visibility: Appears for 1 minute right after full hour (XX:00:00 - XX:00:59)
            val isFooterHourlyVisible = (currentMinuteInt == 0)

            // Date font size: expands when footer is hidden, +5% base increase
            val dateSize = if (isLandscape) {
                if (isFooterHourlyVisible) 34.sp else 38.sp
            } else {
                if (isFooterHourlyVisible) 25.5.sp else 27.5.sp
            }
            val badgeSize = if (isLandscape) 7.5.sp else 6.5.sp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Main Clock Row (HH : mm  ss)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Hour
                    StylizedClockText(
                        text = hourStr,
                        fontSize = mainDigitSize,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        theme = activeTheme,
                        textAlign = TextAlign.Center
                    )

                    // Blinking Colon
                    Text(
                        text = ":",
                        color = if (activeTheme.isOutlineStyle) activeTheme.fillColor else activeTheme.primaryText,
                        fontSize = mainDigitSize,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.alpha(if (isColonVisible) 1f else 0.04f),
                        textAlign = TextAlign.Center
                    )

                    // Minute
                    StylizedClockText(
                        text = minuteStr,
                        fontSize = mainDigitSize,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        theme = activeTheme,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    // Seconds (aligned flush with bottom baseline)
                    StylizedClockText(
                        text = secondStr,
                        fontSize = secondDigitSize,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        theme = activeTheme,
                        isSecondary = true,
                        modifier = Modifier
                            .align(Alignment.Bottom)
                            .padding(bottom = (mainDigitSize.value * 0.05f).dp)
                    )
                }

                if (isLandscape) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Cycle in Landscape:
                    // 00..24s: Full Date ("Niedziela, 29 listopada 2026")
                    // 25..29s (5s): NameDays & Holidays ("Imieniny: Błażeja, Saturnina")
                    // 30..54s: Full Date (returns right on half-minute mark)
                    // 55..59s (5s): NameDays & Holidays
                    AnimatedContent(
                        targetState = isLandscapeNameDaysCycle,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "LandscapeCalendarCycle"
                    ) { showNameDays ->
                        if (showNameDays) {
                            Text(
                                text = fullCalendarInfoText,
                                color = activeTheme.mutedText,
                                fontSize = if (fullCalendarInfoText.length > 36) 24.sp else 28.sp,
                                fontFamily = ImpactHeavyFont,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = dateString,
                                color = activeTheme.mutedText,
                                fontSize = dateSize,
                                fontFamily = ImpactHeavyFont,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // ==========================================
                    // UKŁAD PIONOWY (PORTRAIT) - DLA TEŚCIOWEJ
                    // ==========================================
                    Spacer(modifier = Modifier.height(20.dp))

                    // 1. Nazwa dnia tygodnia (np. "Niedziela")
                    Text(
                        text = dayOfWeekName,
                        color = activeTheme.primaryText,
                        fontSize = 32.sp,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // 2. Numer dnia (np. "29") - duży, wyraźny, centralny
                    Text(
                        text = currentDay.toString(),
                        color = if (activeTheme.isOutlineStyle) activeTheme.fillColor else activeTheme.primaryText,
                        fontSize = 58.sp,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // 3. Miesiąc słownie (np. "listopada")
                    Text(
                        text = monthName,
                        color = activeTheme.mutedText,
                        fontSize = 28.sp,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // 4. Rok (np. "2026")
                    Text(
                        text = currentYear.toString(),
                        color = activeTheme.mutedText.copy(alpha = 0.85f),
                        fontSize = 22.sp,
                        fontFamily = ImpactHeavyFont,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Święto (jeśli przypada w ten dzień)
                    if (holidayText != null) {
                        Text(
                            text = "★ $holidayText",
                            color = activeTheme.primaryText,
                            fontSize = 17.sp,
                            fontFamily = ImpactHeavyFont,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // 6. Imieniny / Namenstage / Name day
                    if (nameDaysText.isNotEmpty()) {
                        Text(
                            text = "${MultiCalendarHelper.nameDayLabel(calendarConfig.lang)}: $nameDaysText",
                            color = activeTheme.mutedText,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Hourly Footer: Google Atomic & Battery status shown for 1 minute after each hour (XX:00:00 - XX:00:59)
                AnimatedVisibility(
                    visible = isFooterHourlyVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (isLandscape) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (NtpTimeProvider.isSynchronized) "● GOOGLE ATOMIC TIME • $zoneOffset" else "○ SYNCING ATOMIC TIME...",
                                    color = activeTheme.mutedText,
                                    fontSize = badgeSize,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = batteryBadgeText,
                                    color = batteryBadgeColor,
                                    fontSize = badgeSize,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (NtpTimeProvider.isSynchronized) "● GOOGLE ATOMIC TIME • $zoneOffset" else "○ SYNCING ATOMIC TIME...",
                                    color = activeTheme.mutedText,
                                    fontSize = badgeSize,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = batteryBadgeText,
                                    color = batteryBadgeColor,
                                    fontSize = badgeSize,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // ========================================================
        // 4 VIRTUAL TOUCH QUADRANTS: 0.5s HIGHLIGHT ACCENT OVERLAY
        // (Totally invisible when idle; lights up quadrant for 0.5s when tapped)
        // ========================================================
        if (activeQuadrantHighlight != ScreenQuadrant.NONE && quadrantActionText != null) {
            val quadrantAlignment = when (activeQuadrantHighlight) {
                ScreenQuadrant.TOP_LEFT -> Alignment.TopStart
                ScreenQuadrant.TOP_RIGHT -> Alignment.TopEnd
                ScreenQuadrant.BOTTOM_LEFT -> Alignment.BottomStart
                ScreenQuadrant.BOTTOM_RIGHT -> Alignment.BottomEnd
                else -> Alignment.Center
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = quadrantAlignment
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .fillMaxHeight(0.5f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(activeTheme.primaryText.copy(alpha = 0.12f))
                        .border(
                            width = 1.5.dp,
                            color = activeTheme.primaryText.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    contentAlignment = quadrantAlignment
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A140F).copy(alpha = 0.90f))
                            .border(
                                width = 1.dp,
                                color = activeTheme.primaryText.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = quadrantActionText ?: "",
                            color = activeTheme.primaryText,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ========================================================
        // BRIGHTNESS SLIDER BAR CONFINED STRICTLY TO BOTTOM-RIGHT QUADRANT
        // In Landscape: Horizontal length inside quadrant
        // In Portrait: Vertical length inside quadrant
        // Visible for 5 seconds after touching; auto-hides 5s after release.
        // ========================================================
        val isSliderVisible = (showBrightnessSliderBar || isHoldingToDim) && !isScreenLocked

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.5f)
                .fillMaxHeight(0.5f)
                .padding(8.dp),
            contentAlignment = if (isLandscape) Alignment.BottomCenter else Alignment.CenterEnd
        ) {
            AnimatedVisibility(
                visible = isSliderVisible,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                if (isLandscape) {
                    // Landscape: Horizontal bar across the bottom-right quadrant width
                    val barWidthDp = (containerWidth.value / 2f - 24f).coerceAtLeast(140f).dp
                    Box(
                        modifier = Modifier
                            .width(barWidthDp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Color(0xFF0F1A14).copy(alpha = 0.94f))
                            .border(
                                width = 1.dp,
                                color = activeTheme.primaryText.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(17.dp)
                            )
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        showBrightnessSliderBar = true
                                        sliderAutoHideEpoch++
                                        val frac = (offset.x / barWidthDp.toPx()).coerceIn(0.01f, 1f)
                                        applyBrightness(frac)
                                        if (frac <= 0.02f) triggerMinFlash()
                                        if (frac >= 0.98f) triggerMaxFlash()
                                    },
                                    onDragEnd = {
                                        sliderAutoHideEpoch++ // 5s timer after release
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        sliderAutoHideEpoch++
                                        val frac = (change.position.x / barWidthDp.toPx()).coerceIn(0.01f, 1f)
                                        applyBrightness(frac)
                                        if (frac <= 0.02f) triggerMinFlash()
                                        if (frac >= 0.98f) triggerMaxFlash()
                                    }
                                )
                            }
                            .padding(3.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val displayedBrightness = if (isCharging) currentBrightness else effectiveBrightness
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(displayedBrightness)
                                .clip(RoundedCornerShape(14.dp))
                                .background(activeTheme.primaryText.copy(alpha = 0.85f))
                        )
                        Text(
                            text = if (isCharging) "${(currentBrightness * 100).toInt()}%" else "${(effectiveBrightness * 100).toInt()}% EKO",
                            color = if (displayedBrightness > 0.4f) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                } else {
                    // Portrait: Vertical bar along the bottom-right quadrant height
                    val barHeightDp = (containerHeight.value / 2f * 0.72f).coerceAtLeast(160f).dp
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(barHeightDp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Color(0xFF0F1A14).copy(alpha = 0.94f))
                            .border(
                                width = 1.dp,
                                color = activeTheme.primaryText.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(19.dp)
                            )
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        showBrightnessSliderBar = true
                                        sliderAutoHideEpoch++
                                        val frac = 1.0f - (offset.y / barHeightDp.toPx()).coerceIn(0.01f, 1f)
                                        applyBrightness(frac)
                                        if (frac <= 0.02f) triggerMinFlash()
                                        if (frac >= 0.98f) triggerMaxFlash()
                                    },
                                    onDragEnd = {
                                        sliderAutoHideEpoch++ // 5s timer after release
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        sliderAutoHideEpoch++
                                        val frac = 1.0f - (change.position.y / barHeightDp.toPx()).coerceIn(0.01f, 1f)
                                        applyBrightness(frac)
                                        if (frac <= 0.02f) triggerMinFlash()
                                        if (frac >= 0.98f) triggerMaxFlash()
                                    }
                                )
                            }
                            .padding(3.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val displayedBrightness = if (isCharging) currentBrightness else effectiveBrightness
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(displayedBrightness)
                                .clip(RoundedCornerShape(16.dp))
                                .background(activeTheme.primaryText.copy(alpha = 0.85f))
                        )
                        Text(
                            text = if (isCharging) "${(currentBrightness * 100).toInt()}%" else "${(effectiveBrightness * 100).toInt()}%",
                            color = if (displayedBrightness > 0.4f) Color.Black else Color.White,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }

        // ========================================================
        // MIN / MAX BRIGHTNESS FLASH NOTIFICATION TOAST
        // ========================================================
        AnimatedVisibility(
            visible = flashNotificationText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A140F).copy(alpha = 0.94f))
                    .border(
                        width = 1.dp,
                        color = when {
                            flashNotificationText?.contains("MINIMUM") == true -> Color(0xFF00E5FF)
                            else -> Color(0xFFFFD54F)
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(
                    text = flashNotificationText ?: "",
                    color = when {
                        flashNotificationText?.contains("MINIMUM") == true -> Color(0xFF00E5FF)
                        else -> Color(0xFFFFD54F)
                    },
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Critical battery top notification banner when <= 10% on battery
        if (isCriticalBattery) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF8B0000).copy(alpha = 0.94f))
                    .border(1.5.dp, Color(0xFFFF1744), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "⚠️ BATERIA $batteryLevel% — PODŁĄCZ ŁADOWARKĘ! EKRAN ZA CHWILĘ ZGAŚNIE",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Subtle bottom-left language & region / Bundesland selector badge
        CalendarRegionBadge(
            config = calendarConfig,
            accentColor = activeTheme.primaryText,
            mutedColor = activeTheme.mutedText,
            enabled = !isScreenLocked,
            onClick = { showCalendarDialog = true },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 4.dp)
        )

        if (showCalendarDialog) {
            CalendarSettingsDialog(
                config = calendarConfig,
                primaryColor = activeTheme.primaryText,
                mutedColor = activeTheme.mutedText,
                onConfigChange = { updated ->
                    calendarConfig = updated
                    MultiCalendarHelper.saveConfig(prefs, updated)
                },
                onAutoDetectNow = {
                    runAutoCalendarDetect()
                },
                onDismiss = { showCalendarDialog = false }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
fun Clock5PortraitPreview() {
    Clock5App()
}

@Preview(showBackground = true, widthDp = 800, heightDp = 390)
@Composable
fun Clock5LandscapePreview() {
    Clock5App()
}
