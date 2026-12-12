package com.muse360.music.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muse360.music.MuseAppState

/**
 * Adaptive 3-Column Android Tablet & Foldable Studio (width >= 840dp):
 * Left NavigationRail | Center Stage | Right Now Playing & Queue Inspector + Persistent Bottom Dock.
 * Auto-hides the right inspector when width < 1000dp (portrait tablet) so the center stage stays spacious.
 */
@Composable
fun TabletStudioLayout(
    appState: MuseAppState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenDevices: () -> Unit,
    centerStage: @Composable () -> Unit,
) {
    val audio by appState.player.state.collectAsState()
    val item = audio.currentItem
    val isWideLayout = LocalConfiguration.current.screenWidthDp >= 1000
    var showInspector by remember { mutableStateOf(isWideLayout) }
    LaunchedEffect(isWideLayout) { showInspector = isWideLayout }

    val railItemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MuseColors.BrandCyan,
        selectedTextColor = MuseColors.PrimaryText,
        indicatorColor = MuseColors.BrandIndigo.copy(alpha = 0.24f),
        unselectedIconColor = MuseColors.SecondaryText,
        unselectedTextColor = MuseColors.SecondaryText,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MuseColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Column 1: Branded NavigationRail
            NavigationRail(
                containerColor = MuseColors.Surface,
                header = {
                    MuseLogoMark(size = 34.dp, showTileBackground = true, modifier = Modifier.padding(vertical = 10.dp))
                },
            ) {
                NavigationRailItem(selected = selectedTab == 0, onClick = { onSelectTab(0) }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home") }, colors = railItemColors)
                NavigationRailItem(selected = selectedTab == 1, onClick = { onSelectTab(1) }, icon = { Icon(Icons.Rounded.Search, null) }, label = { Text("Search") }, colors = railItemColors)
                NavigationRailItem(selected = selectedTab == 2, onClick = { onSelectTab(2) }, icon = { Icon(Icons.Rounded.LibraryMusic, null) }, label = { Text("Library") }, colors = railItemColors)
                NavigationRailItem(selected = selectedTab == 3, onClick = { onSelectTab(3) }, icon = { Icon(Icons.Rounded.Radio, null) }, label = { Text("Radio") }, colors = railItemColors)
                NavigationRailItem(selected = selectedTab == 4, onClick = { onSelectTab(4) }, icon = { Icon(Icons.Rounded.Download, null) }, label = { Text("Offline") }, colors = railItemColors)
            }
            VerticalDivider(color = MuseColors.Hairline)

            // Column 2: Center Stage
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                centerStage()
            }

            // Column 3: Right Contextual Inspector (Now Playing + Signal Path + Queue)
            if (showInspector) {
                VerticalDivider(color = MuseColors.Hairline)
                Column(
                    modifier = Modifier
                        .width(308.dp)
                        .fillMaxHeight()
                        .background(MuseColors.Surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Now Playing", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (item != null) {
                        ArtworkBox(url = item.coverUrl, seed = item.id, size = 236.dp, cornerRadius = 16.dp, modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onOpenNowPlaying))
                        Text(item.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.subtitle, color = MuseColors.SecondaryText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MuseColors.SurfaceElevated)
                                .border(1.dp, MuseColors.Hairline, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("Signal Path · ${audio.signalPath.sourceLabel}", color = MuseColors.BrandCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${audio.signalPath.transportLabel} · ${audio.signalPath.loudnessLabel}", color = MuseColors.SecondaryText, fontSize = 11.sp)
                        }
                        Text("Up Next (${audio.queueState.items.size})", color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsIndexed(audio.queueState.items) { idx, qItem ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { appState.player.jumpToQueueIndex(idx) }.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ArtworkBox(url = qItem.coverUrl, seed = qItem.id, size = 34.dp, cornerRadius = 7.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text(qItem.title, color = if (idx == audio.queueState.currentIndex) MuseColors.BrandCyan else MuseColors.PrimaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(qItem.subtitle, color = MuseColors.SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.height(24.dp))
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            MuseLogoMark(size = 44.dp, showTileBackground = true)
                            Text("Select any song, album, playlist, or radio station to start listening.", color = MuseColors.SecondaryText, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Spectrum hairline progress strip above dock
        Box(Modifier.fillMaxWidth().height(2.5.dp).background(MuseColors.Hairline)) {
            if (item != null) {
                Box(
                    Modifier
                        .fillMaxWidth(if (item.isLiveRadio) 1f else audio.progress.toFloat().coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(MuseColors.BrandGradientHorizontal),
                )
            }
        }

        // Persistent Bottom Studio Player Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MuseColors.SurfaceElevated)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.width(240.dp).clickable { if (item != null) onOpenNowPlaying() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ArtworkBox(url = item?.coverUrl, seed = item?.id ?: "idle", size = 44.dp, cornerRadius = 9.dp)
                Column {
                    Text(item?.title ?: "Muse Music", color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item?.subtitle ?: "Ready to play", color = MuseColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                IconButton(onClick = { appState.player.previousTrack() }) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = MuseColors.PrimaryText) }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MuseColors.PrimaryText)
                        .clickable { appState.player.togglePlayPause() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (audio.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = MuseColors.Background, modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = { appState.player.nextTrack(manual = true) }) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = MuseColors.PrimaryText) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onOpenDevices) {
                    Icon(Icons.Rounded.SpeakerGroup, contentDescription = "Speakers & Jam", tint = MuseColors.BrandCyan)
                }
                IconButton(onClick = { showInspector = !showInspector }) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ViewSidebar,
                        contentDescription = if (showInspector) "Hide Inspector" else "Show Inspector",
                        tint = if (showInspector) MuseColors.BrandCyan else MuseColors.SecondaryText,
                    )
                }
            }
        }
    }
}
