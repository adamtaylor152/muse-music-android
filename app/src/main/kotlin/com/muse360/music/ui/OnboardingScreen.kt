package com.muse360.music.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muse360.music.MuseAppState
import com.muse360.music.model.PairingUriParser
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(appState: MuseAppState) {
    val scope = rememberCoroutineScope()
    val discovered by appState.lanDiscovery.servers.collectAsState()

    var mode by remember { mutableIntStateOf(0) } // 0 = Quick Pair, 1 = Direct Sign In
    var pairUri by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf("http://192.168.1.50:4000") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        appState.lanDiscovery.start()
        onDispose { appState.lanDiscovery.stop() }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MuseColors.BrandIndigo,
        unfocusedBorderColor = MuseColors.Hairline,
        focusedContainerColor = MuseColors.SurfaceElevated,
        unfocusedContainerColor = MuseColors.SurfaceElevated,
        focusedTextColor = MuseColors.PrimaryText,
        unfocusedTextColor = MuseColors.PrimaryText,
        focusedLabelColor = MuseColors.BrandCyan,
        unfocusedLabelColor = MuseColors.SecondaryText,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MuseColors.BrandCyan.copy(alpha = 0.16f),
                        MuseColors.BrandViolet.copy(alpha = 0.12f),
                        MuseColors.Background,
                        MuseColors.Background,
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))

        // Branded App Hero
        MuseLogoMark(size = 68.dp, showTileBackground = true)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MuseBrandLockup(fontSize = 30.sp, showIcon = false)
            Text(
                "Lossless local streaming, Sweet Fades, synced karaoke lyrics, and multi-room audio from your Muse 360 server.",
                color = MuseColors.SecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }

        // Native Segmented Switcher (no stacked web forms!)
        val segShape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(segShape)
                .background(MuseColors.Surface)
                .border(1.dp, MuseColors.Hairline, segShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf("QR / Pair Code", "Password").forEachIndexed { idx, label ->
                val selected = mode == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) MuseColors.SurfaceHighlight else Color.Transparent,
                        )
                        .then(
                            if (selected) Modifier.border(1.dp, MuseColors.BrandIndigo.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            else Modifier,
                        )
                        .clickable {
                            mode = idx
                            errorMsg = null
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        color = if (selected) MuseColors.PrimaryText else MuseColors.SecondaryText,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        // Primary Connection Obsidian Card
        val cardShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MuseColors.Surface)
                .border(1.dp, MuseColors.Hairline, cardShape)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (mode == 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MuseColors.BrandCyan)
                    Text("Quick Pair from Muse 360", fontWeight = FontWeight.Bold, color = MuseColors.PrimaryText, fontSize = 15.sp)
                }
                Text(
                    "Open Muse 360 → Music → Mobile & Pairing and copy or scan your pairing link.",
                    color = MuseColors.SecondaryText,
                    fontSize = 12.sp,
                )
                OutlinedTextField(
                    value = pairUri,
                    onValueChange = { pairUri = it },
                    label = { Text("Paste musemusic://pair?code=… URI") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                MusePrimaryButton(
                    text = if (busy) "Pairing…" else "Pair Device",
                    enabled = !busy && pairUri.isNotBlank(),
                    onClick = {
                        val parsed = PairingUriParser.parse(pairUri)
                        if (parsed == null) {
                            errorMsg = "Invalid pairing URI. Copy the link from Muse 360 → Mobile & Pairing."
                            return@MusePrimaryButton
                        }
                        busy = true
                        errorMsg = null
                        scope.launch {
                            appState.redeemPairing(parsed)
                            busy = false
                        }
                    },
                )
            } else {
                Text("Direct Server Sign In", fontWeight = FontWeight.Bold, color = MuseColors.PrimaryText, fontSize = 15.sp)
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Server URL (LAN or Public)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username (blank for Home Mode)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (busy) {
                    Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MuseColors.BrandCyan, modifier = Modifier.size(26.dp))
                    }
                } else {
                    MusePrimaryButton(
                        text = "Connect to Server",
                        enabled = serverUrl.isNotBlank(),
                        onClick = {
                            busy = true
                            errorMsg = null
                            scope.launch {
                                val res = appState.login(serverUrl, username, password)
                                res.onFailure { errorMsg = it.message ?: "Login failed" }
                                busy = false
                            }
                        },
                    )
                }
            }
        }

        errorMsg?.let { msg ->
            Text(
                msg,
                color = MuseColors.DangerRed,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MuseColors.DangerRed.copy(alpha = 0.12f))
                    .padding(12.dp),
            )
        }

        // Local Wi-Fi Discovery Card
        val lanShape = RoundedCornerShape(18.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(lanShape)
                .background(MuseColors.Surface.copy(alpha = 0.85f))
                .border(1.dp, MuseColors.Hairline, lanShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = MuseColors.BrandCyan, modifier = Modifier.size(18.dp))
                Text("Nearby LAN Servers", fontWeight = FontWeight.Bold, color = MuseColors.BrandCyan, fontSize = 14.sp)
            }
            if (discovered.isEmpty()) {
                Text(
                    "Listening for local Muse 360 servers on your Wi-Fi network…",
                    color = MuseColors.SecondaryText,
                    fontSize = 12.sp,
                )
            } else {
                discovered.forEach { srv ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MuseColors.SurfaceElevated)
                            .border(1.dp, MuseColors.Hairline, RoundedCornerShape(12.dp))
                            .clickable {
                                serverUrl = srv.baseUrl
                                mode = 1
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MuseLogoMark(size = 30.dp, showTileBackground = true)
                        Column(Modifier.weight(1f)) {
                            Text(srv.name, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(srv.baseUrl, color = MuseColors.BrandCyan, fontSize = 12.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MuseColors.SecondaryText)
                    }
                }
            }
        }
    }
}
