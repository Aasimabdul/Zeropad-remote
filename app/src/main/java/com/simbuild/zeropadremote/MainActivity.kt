package com.simbuild.zeropadremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.sqrt

private val Night = Color(0xFF080D18)
private val Panel = Color(0xFF111B2B)
private val Edge = Color(0xFF263A52)
private val Cyan = Color(0xFF4DE1F0)
private val White = Color(0xFFF0F6FC)
private val Muted = Color(0xFF9CB0C5)

class MainActivity : ComponentActivity() {
    private val transport = GamepadTransportClient()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 24)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 24)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Cyan, onPrimary = Night, onBackground = White, onSurface = White)) {
                RemoteScreen(transport)
            }
        }
    }
    override fun onDestroy() { transport.close(); super.onDestroy() }
}

@Composable
private fun RemoteScreen(transport: GamepadTransportClient) {
    var host by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var connected by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Connect to your Windows server") }
    var rtt by remember { mutableStateOf("—") }
    val buttons = remember { mutableStateListOf<String>() }
    var lx by remember { mutableFloatStateOf(0f) }
    var ly by remember { mutableFloatStateOf(0f) }
    var rx by remember { mutableFloatStateOf(0f) }
    var ry by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val snapshot by rememberUpdatedState(GamepadSnapshot(buttons.toSet(), lx, ly, rx, ry, if ("LT" in buttons) 1f else 0f, if ("RT" in buttons) 1f else 0f))
    LaunchedEffect(connected) {
        if (connected) while (isActive) {
            withContext(Dispatchers.IO) { transport.send(snapshot) }
            delay(16)
        }
    }
    LaunchedEffect(connected) {
        if (connected) while (isActive) {
            val ack = withContext(Dispatchers.IO) { transport.receiveAck() }
            if (ack.received) {
                rtt = ack.roundTripMs?.let { "${it} ms" } ?: "—"
                status = if (ack.virtualOutput) "Connected · controller ready" else "Connected · driver unavailable"
            }
        }
    }
    DisposableEffect(Unit) { onDispose { transport.close() } }
    Surface(Modifier.fillMaxSize(), color = Night) {
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("ZeroPad", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("REMOTE CONTROLLER", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Text(status, color = if (connected) Cyan else Muted, fontSize = 11.sp, maxLines = 1)
                Text("RTT  $rtt", color = White, fontSize = 12.sp)
            }
            if (!connected) {
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(host, { host = it }, Modifier.weight(1.4f), label = { Text("Windows PC IP") }, singleLine = true)
                    OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(6) }, Modifier.weight(0.8f), label = { Text("6-digit PIN") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                    Button(onClick = {
                        status = "Connecting…"
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) { transport.connect(host.trim(), pin.trim(), TransportMode.WIFI) }
                                connected = true
                                status = "Connected · sending input"
                            } catch (e: Exception) { status = e.message ?: "Connection failed" }
                        }
                    }, enabled = host.isNotBlank() && pin.length == 6, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)) { Text("CONNECT", fontWeight = FontWeight.Bold) }
                }
                Text("Keep phone and PC on the same private Wi-Fi network.", color = Muted, fontSize = 11.sp)
            } else {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LEFT STICK", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        Joystick(Modifier.weight(1f).fillMaxWidth()) { x, y -> lx = x; ly = y }
                    }
                    Column(Modifier.weight(0.75f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("D-PAD", color = Muted, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { GameKey("←", "LEFT", buttons); GameKey("↑", "UP", buttons); GameKey("→", "RIGHT", buttons) }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { GameKey("↓", "DOWN", buttons); GameKey("SEL", "SELECT", buttons, wide = true); GameKey("START", "START", buttons, wide = true) }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { GameKey("LB", "LB", buttons); GameKey("LT", "LT", buttons); GameKey("RB", "RB", buttons); GameKey("RT", "RT", buttons) }
                    }
                    Column(Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("FACE BUTTONS", color = Muted, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { GameKey("Y", "Y", buttons, round = true); GameKey("X", "X", buttons, round = true) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { GameKey("B", "B", buttons, round = true); GameKey("A", "A", buttons, round = true) }
                    }
                    Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("RIGHT STICK", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        Joystick(Modifier.weight(1f).fillMaxWidth()) { x, y -> rx = x; ry = y }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { transport.close(); connected = false; buttons.clear(); lx = 0f; ly = 0f; rx = 0f; ry = 0f; status = "Disconnected" }, colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = Cyan)) { Text("DISCONNECT") }
                }
            }
        }
    }
}

@Composable
private fun GameKey(label: String, code: String, pressed: MutableList<String>, round: Boolean = false, wide: Boolean = false) {
    val shape = if (round) CircleShape else RoundedCornerShape(10.dp)
    Box(
        Modifier.size(if (wide) 60.dp else 42.dp, 42.dp)
            .background(if (code in pressed) Cyan else Panel, shape)
            .border(1.dp, if (code in pressed) Cyan else Edge, shape)
            .pointerInput(code) {
                awaitEachGesture {
                    awaitFirstDown()
                    if (code !in pressed) pressed.add(code)
                    try { awaitPointerEventScope { while (true) { val event = awaitPointerEvent(); if (event.changes.none { it.pressed }) break } } }
                    finally { pressed.remove(code) }
                }
            },
        contentAlignment = Alignment.Center
    ) { Text(label, color = if (code in pressed) Night else White, fontSize = if (wide) 9.sp else 13.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun Joystick(modifier: Modifier, onMove: (Float, Float) -> Unit) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    Canvas(modifier.pointerInput(Unit) {
        fun update(position: Offset) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = min(size.width, size.height) * 0.36f
            var dx = (position.x - center.x) / radius
            var dy = (position.y - center.y) / radius
            val length = sqrt(dx * dx + dy * dy)
            if (length > 1f) { dx /= length; dy /= length }
            knob = Offset(dx, dy)
            onMove(dx.coerceIn(-1f, 1f), dy.coerceIn(-1f, 1f))
        }
        detectDragGestures(onDragStart = ::update, onDrag = { change, _ -> update(change.position) }, onDragEnd = { knob = Offset.Zero; onMove(0f, 0f) }, onDragCancel = { knob = Offset.Zero; onMove(0f, 0f) })
    }) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) * 0.36f
        drawCircle(Panel, radius = radius, center = center)
        drawCircle(Edge, radius = radius, center = center, style = Stroke(width = 3.dp.toPx()))
        drawCircle(Edge, radius = radius * 0.55f, center = center, style = Stroke(width = 1.dp.toPx()))
        drawCircle(Cyan, radius = radius * 0.31f, center = Offset(center.x + knob.x * radius, center.y + knob.y * radius))
    }
}
