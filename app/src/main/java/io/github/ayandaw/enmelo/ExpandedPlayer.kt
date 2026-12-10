package io.github.ayandaw.enmelo

import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

// ===================== CAPSULE TWEAKS =====================
// The capsule that appears on the slider's dot (skip total, or the fast-forward icon).
private val THICK_TRACK = 14.dp                 // slider height while dragged; the capsule uses the same height
private val THICK_CAPSULE = 16.dp
private const val CAPSULE_RATIO = 2f            // width = height x ratio (2 means 2:1)
private val CAPSULE_TEXT_SIZE = 10.sp            // size of "+10", "-5", "0"
private val CAPSULE_TEXT_WEIGHT = FontWeight.Bold
private val CAPSULE_TEXT_COLOR = Color.White
private val CAPSULE_ICON_SIZE = 15.dp           // fast-forward icon (the drawing has empty margin, so it looks smaller)
private val CAPSULE_PADDING = 2.dp              // minimum gap between the text and the capsule's ends;
// the capsule only gets wider than 2:1 if the text needs more room
// ==========================================================

fun formatTime(ms: Long): String {
    if (ms < 0) return "0:00"
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandedPlayer(controller: MediaController, songs: List<Song>, gestures: GesturePrefs, onClose: () -> Unit, onQueue: () -> Unit) {
    BackHandler(onBack = onClose)
    val state = rememberPlayerState(controller)
    val song = remember(state.mediaId, songs) { songs.firstOrNull { it.id.toString() == state.mediaId } }
    var dragging by remember { mutableStateOf<Float?>(null) }
    val fraction = if (state.duration > 0)
        (state.position.toFloat() / state.duration).coerceIn(0f, 1f) else 0f
    var menuOpen by remember { mutableStateOf(false) }
    val menuBlur by animateDpAsState(if (menuOpen) 24.dp else 0.dp, tween(200), label = "menuBlur")

    // Effects shown on the slider's dot: double-tap skip and hold-for-2x
    var skipActive by remember { mutableStateOf(false) }
    var skipTick by remember { mutableIntStateOf(0) }       // restarts the hide timer on every double tap
    var boosted by remember { mutableStateOf(false) }       // true while holding for 2x speed
    var effectText by remember { mutableStateOf("") }      // skip total shown in the capsule, like "+30s"
    var effectKind by remember { mutableIntStateOf(0) }    // 0 = skip text, 1 = fast-forward icon
    LaunchedEffect(skipTick) {
        if (skipTick > 0) { delay(700); skipActive = false }
    }


    Surface(Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) {
        BlurredBackdrop(song)
        LazyColumn(
            Modifier.fillMaxSize().blur(menuBlur).systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Box(Modifier.fillMaxWidth().padding(8.dp)) {
                    PlainIconButton(R.drawable.ic_down, "Close", onClose, size = 48.dp)
                }
            }
            item {
                val context = LocalContext.current
                val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
                var volumeShown by remember { mutableStateOf<Float?>(null) }
                val haptic = LocalHapticFeedback.current

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 50.dp)
                ) {
                    AlbumArt(
                        song, 340.dp,
                        modifier = Modifier
                            .pointerInput(gestures) {
                                var lastUp = 0L
                                var lastZone = 0
                                var total = 0          // net seconds skipped in this run (forward minus back)
                                var chainId: String? = null   // the song this run started on
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    var aborted = false
                                    var upTime = 0L
                                    val timedOut = withTimeoutOrNull(700L) {
                                        while (!aborted) {
                                            val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                            if (c == null || c.isConsumed ||
                                                (c.position - down.position).getDistance() > viewConfiguration.touchSlop
                                            ) {
                                                aborted = true            // finger moved or a drag took over
                                            } else if (!c.pressed) {
                                                upTime = c.uptimeMillis   // clean tap: finger lifted
                                                aborted = true
                                            }
                                        }
                                    } == null

                                    if (timedOut) {                       // held still for 700 ms: 2x speed until release
                                        lastUp = 0L
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        controller.setPlaybackSpeed(gestures.boostSpeed)
                                        effectKind = 1
                                        boosted = true
                                        try {
                                            do {
                                                val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                            } while (c != null && c.pressed)
                                        } finally {
                                            controller.setPlaybackSpeed(1f)
                                            boosted = false
                                        }
                                    } else if (upTime > 0L) {
                                        // only the left and right quarters of the art count
                                        val zone = when {
                                            down.position.x < size.width * 0.25f -> -1
                                            down.position.x > size.width * 0.75f -> 1
                                            else -> 0
                                        }
                                        val step = gestures.skipSeconds
                                        // a single tap right after a skip keeps skipping
                                        val chaining = gestures.skipEnabled && skipActive && zone != 0
                                        val isDouble = gestures.skipEnabled && zone != 0 && zone == lastZone &&
                                                down.uptimeMillis - lastUp < viewConfiguration.doubleTapTimeoutMillis
                                        if (chaining || isDouble) {
                                            lastUp = 0L
                                            lastZone = 0
                                            // a different song means a fresh count
                                            val id = controller.currentMediaItem?.mediaId
                                            if (id != chainId) { total = 0; chainId = id }
                                            val dur = controller.duration.takeIf { it != C.TIME_UNSET } ?: Long.MAX_VALUE
                                            val from = controller.currentPosition
                                            val to = (from + zone * step * 1000L).coerceIn(0L, dur)
                                            controller.seekTo(to)
                                            // count only what was really skipped (stops at the start / end of the song)
                                            val moved = ((to - from) / 1000f).roundToInt()
                                            total = if (chaining) total + moved else moved
                                            if (moved != 0 || chaining) {
                                                effectKind = 0
                                                effectText = (if (total > 0) "+" else if (total < 0) "−" else "") + abs(total)
                                                skipActive = true
                                                skipTick++
                                            }
                                        } else {
                                            lastUp = upTime               // first tap: remember when and where
                                            lastZone = zone
                                        }
                                    } else {
                                        lastUp = 0L                       // it was a drag
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                var total = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { total = 0f },
                                    onDragCancel = { total = 0f },
                                    onDragEnd = {
                                        if (total > 120f) controller.seekToPreviousMediaItem()
                                        else if (total < -120f) controller.seekToNextMediaItem()
                                    },
                                    onHorizontalDrag = { _, dx -> total += dx }
                                )
                            }
                            .pointerInput(Unit) {
                                val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                var startVolume = 0
                                var dragged = 0f
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        startVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                                        dragged = 0f
                                        volumeShown = startVolume / max.toFloat()
                                    },
                                    onDragEnd = { volumeShown = null },
                                    onDragCancel = { volumeShown = null },
                                    onVerticalDrag = { _, dy ->
                                        dragged += dy
                                        val level = (startVolume - dragged / size.height * max)
                                            .roundToInt().coerceIn(0, max)
                                        audio.setStreamVolume(AudioManager.STREAM_MUSIC, level, 0)
                                        volumeShown = level / max.toFloat()
                                    }
                                )
                            },
                        shape = RoundedCornerShape(10.dp)
                    )
                    volumeShown?.let { v ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            val percent = (v * 100).roundToInt()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VolumeIcon(percent)
                                Text(
                                    "$percent%",
                                    color = Color.White,
                                    modifier = Modifier.width(48.dp),
                                    textAlign = TextAlign.End,
                                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp)) {
                    Text(
                        state.title, style = MaterialTheme.typography.titleLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        state.artist, style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    val seekSource = remember { MutableInteractionSource() }
                    val isDragged by seekSource.collectIsDraggedAsState()
                    val isPressed by seekSource.collectIsPressedAsState()
                    val active = isDragged || isPressed
                    val trackHeight by animateDpAsState(
                        targetValue = if (active) THICK_TRACK else 3.dp,
                        animationSpec = tween(150), label = "trackHeight"
                    )
                    val dotSize by animateDpAsState(
                        targetValue = if (active) 6.dp else 16.dp,
                        animationSpec = tween(150), label = "dotSize"
                    )
                    val accent = MaterialTheme.colorScheme.primary
                    val dotColor by animateColorAsState(
                        targetValue = accent, // The color of slider dot, put if else if anything else color combination needed
                        animationSpec = tween(150), label = "dotColor"
                    )
                    // Touching the slider cancels every effect on the spot: no fade, the slider takes over
                    LaunchedEffect(active) {
                        if (active) {
                            skipActive = false
                            if (boosted) { boosted = false; controller.setPlaybackSpeed(1f) }
                        }
                    }
                    val effect by animateFloatAsState(
                        targetValue = if (!active && (skipActive || boosted)) 1f else 0f,
                        animationSpec = if (active) snap() else tween(200), label = "dotEffect"
                    )
                    val textMeasurer = rememberTextMeasurer()
                    val effectStyle = MaterialTheme.typography.labelSmall.copy(
                        fontSize = CAPSULE_TEXT_SIZE, lineHeight = CAPSULE_TEXT_SIZE * 1.2f, fontWeight = CAPSULE_TEXT_WEIGHT
                    )
                    val boostPainter = painterResource(R.drawable.ic_fastforward)
                    val seekColors = SliderDefaults.colors(
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                    Slider(
                        value = dragging ?: fraction,
                        onValueChange = { dragging = it },
                        onValueChangeFinished = {
                            dragging?.let { controller.seekTo((it * state.duration).toLong()) }
                            dragging = null
                        },
                        enabled = state.duration > 0,
                        interactionSource = seekSource,
                        colors = seekColors,
                        thumb = { Spacer(Modifier.size(16.dp)) },
                        track = { sliderState ->
                            Canvas(Modifier.fillMaxWidth().height(trackHeight)) {
                                val h = size.height
                                val corner = CornerRadius(h / 2, h / 2)
                                val thumbHalf = 8.dp.toPx()
                                val center = thumbHalf + sliderState.value * (size.width - 2 * thumbHalf)
                                val fillEnd = (center + if (active) h / 2 else 0f).coerceAtMost(size.width)
                                drawRoundRect(Color.White.copy(alpha = 0.3f), size = size, cornerRadius = corner)
                                drawRoundRect(Color.White, size = Size(fillEnd, h), cornerRadius = corner)
                                // the dot stretches into a capsule (same height as the resting dot)
                                val baseR = dotSize.toPx() / 2
                                val isIcon = effectKind == 1
                                val layout = if (effect > 0f && !isIcon) textMeasurer.measure(effectText, effectStyle) else null
                                // 2:1 capsule, as tall as the thick (dragged) slider
                                val fixedH = THICK_CAPSULE.toPx()
                                val fixedW = fixedH * CAPSULE_RATIO
                                val targetW = if (layout != null) maxOf(fixedW, layout.size.width + 2 * CAPSULE_PADDING.toPx()) else fixedW
                                val capW = 2 * baseR + (targetW - 2 * baseR) * effect
                                val capH = 2 * baseR + (fixedH - 2 * baseR) * effect
                                val capX = center.coerceIn(capW / 2, size.width - capW / 2)
                                drawRoundRect(
                                    dotColor,
                                    topLeft = Offset(capX - capW / 2, h / 2 - capH / 2),
                                    size = Size(capW, capH),
                                    cornerRadius = CornerRadius(capH / 2, capH / 2)
                                )
                                if (layout != null) {
                                    drawText(
                                        layout,
                                        color = CAPSULE_TEXT_COLOR.copy(alpha = effect),
                                        topLeft = Offset(capX - layout.size.width / 2f, h / 2 - layout.size.height / 2f)
                                    )
                                } else if (isIcon && effect > 0f) {
                                    val iconPx = CAPSULE_ICON_SIZE.toPx()
                                    translate(capX - iconPx / 2, h / 2 - iconPx / 2) {
                                        with(boostPainter) {
                                            draw(size = Size(iconPx, iconPx), alpha = effect, colorFilter = ColorFilter.tint(Color.White))
                                        }
                                    }
                                }
                            }
                        }
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatTime(dragging?.let { (it * state.duration).toLong() } ?: state.position),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(formatTime(state.duration), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayModeButton(
                        current = playModeOf(state.shuffle, state.repeat),
                        onSelect = { controller.applyPlayMode(it) },
                        onMenuChange = { menuOpen = it }
                    )
                    PlainIconButton(R.drawable.ic_previous, "Previous",
                        { controller.seekToPreviousMediaItem() }, size = 56.dp)
                    RoundPlayButton(
                        state.isPlaying,
                        { if (state.isPlaying) controller.pause() else controller.play() },
                        size = 88.dp
                    )
                    PlainIconButton(R.drawable.ic_next, "Next",
                        { controller.seekToNextMediaItem() }, size = 56.dp)
                    PlainIconButton(R.drawable.ic_queue, "Queue", onQueue, size = 44.dp)
                }
            }
        }
    }
}