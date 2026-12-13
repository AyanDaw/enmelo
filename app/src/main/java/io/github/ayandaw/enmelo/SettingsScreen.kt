package io.github.ayandaw.enmelo

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

val FallbackAccent = Color(0xFF1F63F2)

data class AccentOption(val key: String, val label: String, val color: Color?)

val accentOptions = listOf(
    AccentOption("phone", "Phone colour", null),
    AccentOption("blue", "Blue", Color(0xFF1F63F2)),
    AccentOption("green", "Green", Color(0xFF2E9E5B)),
    AccentOption("pink", "Pink", Color(0xFFE0457B)),
    AccentOption("orange", "Orange", Color(0xFFF08A24))
)

fun accentColor(key: String): Color? = accentOptions.firstOrNull { it.key == key }?.color

@Composable
fun phoneAccent(): Color? {
    if (Build.VERSION.SDK_INT < 31) return null
    val ctx = LocalContext.current
    return if (isSystemInDarkTheme()) dynamicDarkColorScheme(ctx).primary
    else dynamicLightColorScheme(ctx).primary
}

// The gesture settings the expanded player uses
data class GesturePrefs(
    val skipEnabled: Boolean = true,
    val skipSeconds: Int = 10,
    val boostSpeed: Float = 2f
)

const val MIN_BOOST = 0.10f
const val MAX_BOOST = 2.00f

private fun round2(v: Float) = (v * 100f).roundToInt() / 100f
private fun fmt2(v: Float) = String.format(Locale.US, "%.2f", v)

// 2.0 -> "2×", 1.5 -> "1.5×", 0.19 -> "0.19×"
fun speedLabel(v: Float): String = fmt2(v).trimEnd('0').trimEnd('.') + "×"

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingRow(title: String, enabled: Boolean = true, trailing: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title, Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (enabled) 1f else 0.4f)
        )
        trailing()
    }
}

@Composable
fun SettingsScreen(
    accentKey: String, onAccentChange: (String) -> Unit,
    gestures: GesturePrefs, onGesturesChange: (GesturePrefs) -> Unit,
    isScanning: Boolean, onScan: () -> Unit, onOpenFolders: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val phone = phoneAccent() ?: FallbackAccent
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.systemBarsPadding().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PlainIconButton(R.drawable.ic_back, "Back", onClose)
                Text("Settings", style = MaterialTheme.typography.titleLarge)
            }

            SectionTitle("Accent colour")
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                accentOptions.forEach { opt ->
                    val selected = opt.key == accentKey
                    Box(
                        Modifier.size(44.dp).clip(CircleShape)
                            .background(opt.color ?: phone)
                            .then(
                                if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                else Modifier
                            )
                            .tapNoRipple { onAccentChange(opt.key) }
                    )
                }
            }
            Text(
                accentOptions.first { it.key == accentKey }.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            SectionTitle("Skip interval")
            SettingRow("Double tap to skip") {
                Switch(
                    checked = gestures.skipEnabled,
                    onCheckedChange = { onGesturesChange(gestures.copy(skipEnabled = it)) },
                )
            }
            SettingRow("Skip amount per tap", enabled = gestures.skipEnabled) {
                var open by remember { mutableStateOf(false) }
                Box {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(if (gestures.skipEnabled) Modifier.tapNoRipple { open = true } else Modifier)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${gestures.skipSeconds} seconds  ▾",
                            color = MaterialTheme.colorScheme.onBackground.copy(
                                alpha = if (gestures.skipEnabled) 1f else 0.4f
                            )
                        )
                    }
                    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                        listOf(5, 10, 30).forEach { s ->
                            DropdownMenuItem(
                                text = { Text("$s seconds") },
                                trailingIcon = { if (s == gestures.skipSeconds) Text("✓") },
                                onClick = {
                                    onGesturesChange(gestures.copy(skipSeconds = s))
                                    open = false
                                }
                            )
                        }
                    }
                }
            }
            // Fast forward: its own row, with the slider and its value inside
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("Fast forward")
                Text(
                    "Speed while you hold the album art (0.10× to 2.00×)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        value = gestures.boostSpeed,
                        onValueChange = { onGesturesChange(gestures.copy(boostSpeed = round2(it))) },
                        valueRange = MIN_BOOST..MAX_BOOST,
                        modifier = Modifier.weight(1f)
                    )
                    // the typed value is applied when the user presses Done
                    var text by remember(gestures.boostSpeed) { mutableStateOf(fmt2(gestures.boostSpeed)) }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        suffix = { Text("×") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            val v = text.replace(',', '.').toFloatOrNull()
                            if (v != null) onGesturesChange(gestures.copy(boostSpeed = round2(v.coerceIn(MIN_BOOST, MAX_BOOST))))
                            else text = fmt2(gestures.boostSpeed)
                        }),
                        modifier = Modifier.width(110.dp).padding(start = 12.dp)
                    )
                }
            }
            SectionTitle("Library")
            Column(   // one rounded card holding both rows
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Scan songs", Modifier.weight(1f))   // weight pushes the rest right
                    if (isScanning) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                    }
                    Button(onClick = onScan, enabled = !isScanning) { Text("Scan") }
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                Row(
                    Modifier.fillMaxWidth().tapNoRipple { onOpenFolders() }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select folders to skip", Modifier.weight(1f))
                    Icon(painterResource(R.drawable.ic_moveforward), contentDescription = null)
                }
            }
        }
    }
}