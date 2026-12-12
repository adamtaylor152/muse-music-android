package com.muse360.music.ui

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muse360.music.MuseAppState
import com.muse360.music.database.LocalSearchResults
import com.muse360.music.database.TrackQualityFilter
import com.muse360.music.model.BatchOfflineManifestItemRequest
import com.muse360.music.model.MobileStreamProfile
import com.muse360.music.model.PlayableItem
import com.muse360.music.model.RadioDirectoryStationDto
import com.muse360.music.model.SyncAlbumDto
import com.muse360.music.model.SyncPlaylistDto
import com.muse360.music.model.SyncTrackDto
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun MuseMainScreen(appState: MuseAppState) {
    val ui by appState.uiState.collectAsState()
    val audio by appState.player.state.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var nowPlayingOpen by remember { mutableStateOf(false) }
    var devicesOpen by remember { mutableStateOf(false) }
    var selectedAlbum by remember { mutableStateOf<SyncAlbumDto?>(null) }
    var selectedPlaylist by remember { mutableStateOf<SyncPlaylistDto?>(null) }
    val isTablet = LocalConfiguration.current.screenWidthDp >= 840

    val centerStage: @Composable () -> Unit = {
        when {
            selectedAlbum != null -> AlbumDetailScreen(appState, selectedAlbum!!, onBack = { selectedAlbum = null })
            selectedPlaylist != null -> PlaylistDetailScreen(appState, selectedPlaylist!!, onBack = { selectedPlaylist = null })
            selectedTab == 0 -> HomeTabScreen(
                appState = appState,
                onOpenAlbum = { selectedAlbum = it },
                onOpenPlaylist = { selectedPlaylist = it },
                onOpenLibrary = { selectedTab = 2 },
                onOpenDevices = { devicesOpen = true },
            )
            selectedTab == 1 -> SearchTabScreen(appState, onOpenAlbum = { selectedAlbum = it })
            selectedTab == 2 -> LibraryTabScreen(appState, onOpenAlbum = { selectedAlbum = it }, onOpenPlaylist = { selectedPlaylist = it })
            selectedTab == 3 -> RadioTabScreen(appState)
            else -> DownloadsAndAudioTabScreen(appState, onOpenDevices = { devicesOpen = true })
        }
    }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MuseColors.BrandCyan,
        selectedTextColor = MuseColors.PrimaryText,
        indicatorColor = MuseColors.BrandIndigo.copy(alpha = 0.24f),
        unselectedIconColor = MuseColors.SecondaryText,
        unselectedTextColor = MuseColors.SecondaryText,
    )

    Box(modifier = Modifier.fillMaxSize().background(MuseColors.Background)) {
        if (isTablet) {
            TabletStudioLayout(
                appState = appState,
                selectedTab = selectedTab,
                onSelectTab = { tab ->
                    selectedTab = tab
                    selectedAlbum = null
                    selectedPlaylist = null
                },
                onOpenNowPlaying = { nowPlayingOpen = true },
                onOpenDevices = { devicesOpen = true },
                centerStage = centerStage,
            )
        } else {
            Scaffold(
                containerColor = MuseColors.Background,
                bottomBar = {
                    Column(Modifier.background(MuseColors.Background)) {
                        audio.currentItem?.let { current ->
                            MiniPlayerBar(
                                appState = appState,
                                item = current,
                                isPlaying = audio.isPlaying,
                                progress = audio.progress,
                                isLiked = current.trackValue?.fileId?.let { it in ui.likedFileIds } == true,
                                onExpand = { nowPlayingOpen = true },
                                onOpenDevices = { devicesOpen = true },
                            )
                        }
                        HorizontalDivider(color = MuseColors.Hairline)
                        NavigationBar(
                            containerColor = MuseColors.Surface,
                            tonalElevation = 0.dp,
                        ) {
                            NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0; selectedAlbum = null; selectedPlaylist = null }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home", fontSize = 11.sp) }, colors = navItemColors)
                            NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1; selectedAlbum = null; selectedPlaylist = null }, icon = { Icon(Icons.Rounded.Search, null) }, label = { Text("Search", fontSize = 11.sp) }, colors = navItemColors)
                            NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2; selectedAlbum = null; selectedPlaylist = null }, icon = { Icon(Icons.Rounded.LibraryMusic, null) }, label = { Text("Library", fontSize = 11.sp) }, colors = navItemColors)
                            NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3; selectedAlbum = null; selectedPlaylist = null }, icon = { Icon(Icons.Rounded.Radio, null) }, label = { Text("Radio", fontSize = 11.sp) }, colors = navItemColors)
                            NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4; selectedAlbum = null; selectedPlaylist = null }, icon = { Icon(Icons.Rounded.Download, null) }, label = { Text("Offline", fontSize = 11.sp) }, colors = navItemColors)
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    centerStage()
                }
            }
        }

        if (nowPlayingOpen) {
            NowPlayingOverlay(appState = appState, onDismiss = { nowPlayingOpen = false })
        }

        if (devicesOpen) {
            DevicesAndJamDialog(appState = appState, onDismiss = { devicesOpen = false })
        }

        ui.toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MuseColors.SurfaceElevated)
                    .border(1.dp, MuseColors.HairlineStrong, RoundedCornerShape(99.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(msg, color = MuseColors.PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    appState: MuseAppState,
    item: PlayableItem,
    isPlaying: Boolean,
    progress: Double,
    isLiked: Boolean,
    onExpand: () -> Unit,
    onOpenDevices: () -> Unit,
) {
    val accent = MuseColors.accentFor(item.subtitle + item.title)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(shape)
            .background(MuseColors.SurfaceElevated)
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.24f), MuseColors.BrandIndigo.copy(alpha = 0.12f), Color.Transparent),
                ),
            )
            .border(1.dp, MuseColors.HairlineStrong, shape)
            .clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ArtworkBox(url = item.coverUrl, seed = item.id, size = 42.dp, cornerRadius = 9.dp)
            Column(Modifier.weight(1f)) {
                Text(item.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.subtitle, color = MuseColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onOpenDevices, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.SpeakerGroup, contentDescription = "Speakers & Jam", tint = MuseColors.BrandCyan, modifier = Modifier.size(20.dp))
            }
            item.trackValue?.let { track ->
                IconButton(onClick = { appState.toggleLike(track) }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) MuseColors.BrandViolet else MuseColors.PrimaryText.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MuseColors.BrandGradient)
                    .clickable { appState.player.togglePlayPause() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color.White.copy(alpha = 0.10f))) {
            Box(
                Modifier
                    .fillMaxWidth(if (item.isLiveRadio) 1f else progress.toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MuseColors.BrandGradientHorizontal),
            )
        }
    }
}

@Composable
private fun HomeTabScreen(
    appState: MuseAppState,
    onOpenAlbum: (SyncAlbumDto) -> Unit,
    onOpenPlaylist: (SyncPlaylistDto) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenDevices: () -> Unit,
) {
    val ui by appState.uiState.collectAsState()
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MuseColors.BrandViolet.copy(alpha = 0.18f),
                        MuseColors.BrandIndigo.copy(alpha = 0.08f),
                        MuseColors.Background,
                        MuseColors.Background,
                    ),
                ),
            ),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MuseBrandLockup(iconSize = 26.dp, fontSize = 20.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MuseColors.SurfaceElevated)
                                .border(1.dp, MuseColors.Hairline, CircleShape)
                                .clickable(onClick = onOpenDevices),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SpeakerGroup, contentDescription = "Speakers & Jam", tint = MuseColors.BrandCyan, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MuseColors.SurfaceElevated)
                                .border(1.dp, MuseColors.Hairline, CircleShape)
                                .clickable { appState.syncNow() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Sync", tint = MuseColors.PrimaryText, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Text(greeting, color = MuseColors.PrimaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    item {
                        QualityBadgePill(
                            text = if (ui.activeRoute.label == "LAN") "● LAN DIRECT" else ui.activeRoute.label,
                            isConnected = ui.activeRoute.label == "LAN",
                        )
                    }
                    item {
                        val pct = if (ui.stats.totalTracks > 0) (ui.stats.losslessTracks * 100) / ui.stats.totalTracks else 0
                        QualityBadgePill("$pct% Lossless", isLossless = true)
                    }
                    if (ui.stats.hiResTracks > 0) {
                        item { QualityBadgePill("✦ ${ui.stats.hiResTracks} Hi-Res", isHiRes = true) }
                    }
                }
            }
        }

        // Quick-access 2x2 grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTileCard(
                        title = "Liked Songs",
                        subtitle = "${ui.stats.likedCount} songs",
                        gradientIcon = true,
                        icon = Icons.Rounded.Favorite,
                        modifier = Modifier.weight(1f),
                        onClick = { appState.playLikedSongs() },
                    )
                    QuickTileCard(
                        title = "Lossless",
                        subtitle = "${ui.stats.losslessTracks} tracks",
                        gradientIcon = false,
                        icon = Icons.Rounded.GraphicEq,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val lossless = ui.tracks.filter { it.lossless }
                            if (lossless.isNotEmpty()) appState.player.playTracks(lossless, 0)
                        },
                    )
                }
                if (ui.playlists.size >= 2) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ui.playlists.take(2).forEach { pl ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MuseColors.SurfaceElevated)
                                    .border(1.dp, MuseColors.Hairline, RoundedCornerShape(12.dp))
                                    .clickable { appState.playPlaylist(pl, 0) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ArtworkBox(url = pl.coverUrl, seed = pl.id, size = 54.dp, cornerRadius = 0.dp)
                                Text(
                                    pl.title,
                                    color = MuseColors.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (ui.roomPresets.isNotEmpty()) {
            item {
                Text("Room Presets", color = MuseColors.PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ui.roomPresets, key = { it.id }) { preset ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MuseColors.SurfaceElevated)
                                .clickable { appState.runRoomPreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(preset.name, color = MuseColors.PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            preset.volume?.let { vol ->
                                Text("$vol%", color = MuseColors.BrandCyan, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        if (ui.dailyMixes.isNotEmpty()) {
            item {
                Text("Daily Mixes", color = MuseColors.PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ui.dailyMixes, key = { it.id }) { mix ->
                        Column(
                            modifier = Modifier.width(146.dp).clickable { appState.playDailyMix(mix) },
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ArtworkBox(url = mix.covers.firstOrNull(), seed = mix.id, size = 146.dp, cornerRadius = 14.dp)
                            Text(mix.title, color = MuseColors.PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(mix.subtitle, color = MuseColors.SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        if (ui.albums.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Recently Added Albums", color = MuseColors.PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "See All",
                        color = MuseColors.BrandCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onOpenLibrary),
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ui.albums.take(15)) { album ->
                        Column(
                            modifier = Modifier.width(146.dp).clickable { onOpenAlbum(album) },
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ArtworkBox(url = album.coverUrl, seed = album.workId, size = 146.dp, cornerRadius = 14.dp)
                            Text(album.title, color = MuseColors.PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(album.artistName, color = MuseColors.SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        if (ui.playlists.isNotEmpty()) {
            item {
                Text("Your Playlists", color = MuseColors.PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ui.playlists.take(12)) { pl ->
                        Column(
                            modifier = Modifier.width(138.dp).clickable { onOpenPlaylist(pl) },
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ArtworkBox(url = pl.coverUrl, seed = pl.id, size = 138.dp, cornerRadius = 14.dp)
                            Text(pl.title, color = MuseColors.PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${pl.trackCount} songs", color = MuseColors.SecondaryText, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (ui.tracks.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Jump Back In", color = MuseColors.PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(MuseColors.BrandGradient)
                            .clickable { appState.player.playTracks(ui.tracks.take(50), 0) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("Play All", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                val cardShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(MuseColors.Surface)
                        .border(1.dp, MuseColors.Hairline, cardShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    val subset = ui.tracks.take(10)
                    subset.forEachIndexed { idx, track ->
                        TrackRow(appState, track) { appState.player.playTracks(ui.tracks.take(50), idx) }
                        if (idx < subset.lastIndex) {
                            HorizontalDivider(color = MuseColors.Hairline, modifier = Modifier.padding(start = 56.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTileCard(
    title: String,
    subtitle: String,
    gradientIcon: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(MuseColors.SurfaceElevated)
            .border(1.dp, MuseColors.Hairline, shape)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    if (gradientIcon) MuseColors.BrandGradient
                    else Brush.linearGradient(listOf(MuseColors.BrandCyan.copy(alpha = 0.35f), MuseColors.SurfaceHighlight)),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.padding(end = 8.dp)) {
            Text(title, color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = MuseColors.SecondaryText, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SearchTabScreen(appState: MuseAppState, onOpenAlbum: (SyncAlbumDto) -> Unit) {
    val ui by appState.uiState.collectAsState()
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(LocalSearchResults()) }

    LaunchedEffect(query) {
        results = if (query.isBlank()) LocalSearchResults() else appState.searchLocal(query)
    }

    val searchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MuseColors.BrandIndigo,
        unfocusedBorderColor = MuseColors.Hairline,
        focusedContainerColor = MuseColors.SurfaceElevated,
        unfocusedContainerColor = MuseColors.SurfaceElevated,
        focusedTextColor = MuseColors.PrimaryText,
        unfocusedTextColor = MuseColors.PrimaryText,
        focusedPlaceholderColor = MuseColors.SecondaryText,
        unfocusedPlaceholderColor = MuseColors.SecondaryText,
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MuseColors.BrandCyan.copy(alpha = 0.12f), MuseColors.Background, MuseColors.Background)),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Search", color = MuseColors.PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Songs, albums, artists, playlists…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MuseColors.SecondaryText) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = searchFieldColors,
            modifier = Modifier.fillMaxWidth(),
        )

        if (query.isBlank()) {
            Text("Browse Your Library", color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "${ui.stats.totalTracks} synced tracks · ${ui.stats.totalAlbums} albums · works offline",
                color = MuseColors.SecondaryText,
                fontSize = 12.sp,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrowseCategoryTile("Hi-Res Audio", "${ui.stats.hiResTracks} tracks", Icons.Rounded.AutoAwesome, MuseColors.HiResGold, Modifier.weight(1f)) {
                        val hiRes = ui.tracks.filter { it.hiRes }
                        if (hiRes.isNotEmpty()) appState.player.playTracks(hiRes, 0)
                    }
                    BrowseCategoryTile("Lossless FLAC", "${ui.stats.losslessTracks} tracks", Icons.Rounded.GraphicEq, MuseColors.BrandCyan, Modifier.weight(1f)) {
                        val lossless = ui.tracks.filter { it.lossless }
                        if (lossless.isNotEmpty()) appState.player.playTracks(lossless, 0)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrowseCategoryTile("Liked Songs", "${ui.stats.likedCount} favorites", Icons.Rounded.Favorite, MuseColors.BrandViolet, Modifier.weight(1f)) {
                        appState.playLikedSongs()
                    }
                    BrowseCategoryTile("Saved Radio", "${ui.radioStations.size} stations", Icons.Rounded.Radio, MuseColors.BrandIndigo, Modifier.weight(1f)) {
                        ui.radioStations.firstOrNull()?.let { appState.player.playRadio(it) }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (results.tracks.isNotEmpty()) {
                    item { Text("Tracks", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    itemsIndexed(results.tracks) { idx, t ->
                        TrackRow(appState, t) { appState.player.playTracks(results.tracks, idx) }
                    }
                }
                if (results.albums.isNotEmpty()) {
                    item { Text("Albums", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    items(results.albums) { album ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenAlbum(album) }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ArtworkBox(url = album.coverUrl, seed = album.workId, size = 46.dp, cornerRadius = 9.dp)
                            Column {
                                Text(album.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold)
                                Text(album.artistName, color = MuseColors.SecondaryText, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseCategoryTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .height(102.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.36f), MuseColors.SurfaceElevated)))
            .border(1.dp, MuseColors.HairlineStrong, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        Column {
            Text(title, color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = MuseColors.PrimaryText.copy(alpha = 0.72f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun LibraryTabScreen(
    appState: MuseAppState,
    onOpenAlbum: (SyncAlbumDto) -> Unit,
    onOpenPlaylist: (SyncPlaylistDto) -> Unit,
) {
    val ui by appState.uiState.collectAsState()
    var subTab by remember { mutableIntStateOf(0) }
    var filter by remember { mutableStateOf(TrackQualityFilter.ALL) }

    val filteredTracks = remember(ui.tracks, ui.likedFileIds, filter) {
        when (filter) {
            TrackQualityFilter.ALL -> ui.tracks
            TrackQualityFilter.HI_RES -> ui.tracks.filter { it.hiRes }
            TrackQualityFilter.LOSSLESS -> ui.tracks.filter { it.lossless }
            TrackQualityFilter.LIKED -> ui.tracks.filter { it.fileId in ui.likedFileIds }
        }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MuseColors.SurfaceElevated,
        labelColor = MuseColors.SecondaryText,
        selectedContainerColor = MuseColors.BrandIndigo,
        selectedLabelColor = Color.White,
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MuseColors.BrandIndigo.copy(alpha = 0.14f), MuseColors.Background, MuseColors.Background)),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Your Library", color = MuseColors.PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)

        // Native segmented pill bar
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
            listOf("Tracks", "Albums", "Playlists", "Artists").forEachIndexed { idx, label ->
                val selected = subTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) MuseColors.SurfaceHighlight else Color.Transparent)
                        .then(
                            if (selected) Modifier.border(1.dp, MuseColors.BrandIndigo.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            else Modifier,
                        )
                        .clickable { subTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        color = if (selected) MuseColors.PrimaryText else MuseColors.SecondaryText,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        if (subTab == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TrackQualityFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label, fontSize = 12.sp) },
                        colors = chipColors,
                    )
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                itemsIndexed(filteredTracks) { idx, t ->
                    TrackRow(appState, t) { appState.player.playTracks(filteredTracks, idx) }
                }
            }
        } else if (subTab == 1) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(ui.albums) { album ->
                    Column(
                        modifier = Modifier.clickable { onOpenAlbum(album) },
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArtworkBox(url = album.coverUrl, seed = album.workId, size = 160.dp, cornerRadius = 14.dp)
                        Text(album.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(album.artistName, color = MuseColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        } else if (subTab == 2) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ui.playlists) { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MuseColors.Surface)
                            .border(1.dp, MuseColors.Hairline, RoundedCornerShape(14.dp))
                            .clickable { onOpenPlaylist(pl) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ArtworkBox(url = pl.coverUrl, seed = pl.id, size = 50.dp, cornerRadius = 10.dp)
                        Column(Modifier.weight(1f)) {
                            Text(pl.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold)
                            Text("${pl.trackCount} songs", color = MuseColors.SecondaryText, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ui.artists) { artist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MuseColors.Surface)
                            .border(1.dp, MuseColors.Hairline, RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ArtworkBox(url = artist.coverUrl, seed = artist.workId, size = 46.dp, cornerRadius = 23.dp)
                        Column {
                            Text(artist.name, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold)
                            Text("${artist.albumCount} albums", color = MuseColors.SecondaryText, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioTabScreen(appState: MuseAppState) {
    val ui by appState.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var directory by remember { mutableStateOf<List<RadioDirectoryStationDto>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    val tags = remember { listOf("lofi", "jazz", "ambient", "electronic", "indie", "classical", "rock", "chillout") }
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MuseColors.SurfaceElevated,
        labelColor = MuseColors.SecondaryText,
        selectedContainerColor = MuseColors.BrandIndigo,
        selectedLabelColor = Color.White,
    )

    fun runSearch(q: String = query, tag: String? = selectedTag) {
        searching = true
        scope.launch {
            directory = runCatching { appState.apiClient.searchRadioDirectory(query = q, tag = tag) }.getOrDefault(emptyList())
            searching = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MuseColors.BrandCyan.copy(alpha = 0.14f), MuseColors.Background, MuseColors.Background)),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Live Radio", color = MuseColors.PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search 40k+ stations…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MuseColors.SecondaryText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MuseColors.BrandIndigo,
                    unfocusedBorderColor = MuseColors.Hairline,
                    focusedContainerColor = MuseColors.SurfaceElevated,
                    unfocusedContainerColor = MuseColors.SurfaceElevated,
                    focusedTextColor = MuseColors.PrimaryText,
                    unfocusedTextColor = MuseColors.PrimaryText,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { runSearch() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MuseColors.BrandIndigo, contentColor = Color.White),
                modifier = Modifier.height(54.dp),
            ) {
                Text(if (searching) "…" else "Go", fontWeight = FontWeight.Bold)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tags) { tag ->
                FilterChip(
                    selected = selectedTag == tag,
                    onClick = {
                        selectedTag = if (selectedTag == tag) null else tag
                        runSearch(tag = selectedTag)
                    },
                    label = { Text("#$tag", fontSize = 12.sp) },
                    colors = chipColors,
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (ui.radioStations.isNotEmpty()) {
                item { Text("Saved Stations", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                items(ui.radioStations) { st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MuseColors.Surface)
                            .border(1.dp, MuseColors.Hairline, RoundedCornerShape(14.dp))
                            .clickable { appState.player.playRadio(st) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ArtworkBox(url = st.favicon, seed = st.id, size = 44.dp, cornerRadius = 10.dp)
                        Column(Modifier.weight(1f)) {
                            Text(st.name, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(listOfNotNull(st.country, st.codec).joinToString(" · "), color = MuseColors.SecondaryText, fontSize = 12.sp)
                        }
                        QualityBadgePill("LIVE", isLossless = true)
                    }
                }
            }
            if (directory.isNotEmpty()) {
                item { Text("Directory Results", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                items(directory) { st ->
                    val saved = ui.radioStations.any { it.streamUrl == st.streamUrl }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MuseColors.Surface)
                            .border(1.dp, MuseColors.Hairline, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(st.name, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(listOfNotNull(st.country, st.codec, st.bitrate?.let { "${it}k" }).joinToString(" · "), color = MuseColors.SecondaryText, fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { appState.toggleSaveRadioStation(st) }) {
                            Text(if (saved) "Saved" else "Save", color = if (saved) MuseColors.BrandCyan else MuseColors.PrimaryText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadsAndAudioTabScreen(
    appState: MuseAppState,
    onOpenDevices: () -> Unit,
) {
    val ui by appState.uiState.collectAsState()
    val audio by appState.player.state.collectAsState()
    val ctx = LocalContext.current
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MuseColors.SurfaceElevated,
        labelColor = MuseColors.SecondaryText,
        selectedContainerColor = MuseColors.BrandIndigo,
        selectedLabelColor = Color.White,
    )
    val cardShape = RoundedCornerShape(16.dp)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Downloads & Audio", color = MuseColors.PrimaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MuseColors.Surface)
                    .border(1.dp, MuseColors.Hairline, cardShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Muse Connect & Multi-Room", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "${ui.players.size} speakers detected · ${if (ui.activeJam != null) "In Jam ${ui.activeJam?.code}" else "No active Jam"}",
                    color = MuseColors.PrimaryText,
                    fontSize = 13.sp,
                )
                MusePrimaryButton(text = "Open Speakers & Muse Jam", onClick = onOpenDevices)
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MuseColors.Surface)
                    .border(1.dp, MuseColors.Hairline, cardShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Offline Storage", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "${Formatter.formatShortFileSize(ctx, ui.offlineUsedBytes)} / ${ui.maxOfflineGb} GB · ${ui.downloadedFileIds.size} tracks downloaded",
                    color = MuseColors.PrimaryText,
                    fontSize = 13.sp,
                )
                ui.downloadProgress?.let { prog ->
                    Text("Downloading ${prog.bundleTitle} (${prog.completedTracks}/${prog.totalTracks})", color = MuseColors.BrandCyan, fontSize = 12.sp)
                    LinearProgressIndicator(progress = { prog.fraction }, modifier = Modifier.fillMaxWidth(), color = MuseColors.BrandCyan, trackColor = MuseColors.SurfaceHighlight)
                }
                val likedPinned = ui.offlineBundles.any { it.bundleKey == "liked" }
                MusePrimaryButton(
                    text = if (likedPinned) "Remove Liked Songs Download" else "Download All Liked Songs",
                    enabled = ui.downloadProgress == null,
                    onClick = {
                        if (likedPinned) appState.unpinOffline("liked")
                        else appState.pinOffline(listOf(BatchOfflineManifestItemRequest(kind = "liked")))
                    },
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Wi-Fi Only Downloads", color = MuseColors.PrimaryText, fontSize = 14.sp)
                    Switch(
                        checked = ui.downloadWifiOnly,
                        onCheckedChange = { appState.updateOfflinePreferences(wifiOnly = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MuseColors.BrandIndigo),
                    )
                }
                if (ui.offlineBundles.isNotEmpty()) {
                    OutlinedButton(onClick = { appState.clearOfflineDownloads() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Clear All Downloads", color = MuseColors.DangerRed)
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(MuseColors.Surface)
                    .border(1.dp, MuseColors.Hairline, cardShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Streaming Quality", color = MuseColors.BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Wi-Fi: ${audio.wifiProfile.displayName}", color = MuseColors.PrimaryText, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MobileStreamProfile.entries) { p ->
                        FilterChip(
                            selected = audio.wifiProfile == p,
                            onClick = { appState.player.setStreamingProfiles(p, audio.cellularProfile) },
                            label = { Text(p.name, fontSize = 11.sp) },
                            colors = chipColors,
                        )
                    }
                }
                Text("Cellular: ${audio.cellularProfile.displayName}", color = MuseColors.PrimaryText, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MobileStreamProfile.entries) { p ->
                        FilterChip(
                            selected = audio.cellularProfile == p,
                            onClick = { appState.player.setStreamingProfiles(audio.wifiProfile, p) },
                            label = { Text(p.name, fontSize = 11.sp) },
                            colors = chipColors,
                        )
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = { appState.signOut() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text("Sign Out & Revoke Device", color = MuseColors.DangerRed, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AlbumDetailScreen(appState: MuseAppState, album: SyncAlbumDto, onBack: () -> Unit) {
    val ui by appState.uiState.collectAsState()
    var songs by remember { mutableStateOf<List<SyncTrackDto>>(emptyList()) }
    LaunchedEffect(album.workId) { songs = appState.albumTracks(album.workId) }

    val bundleKey = "album:${album.workId}"
    val isPinned = ui.offlineBundles.any { it.bundleKey == bundleKey }
    val accent = MuseColors.accentFor(album.workId)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.28f), MuseColors.Background, MuseColors.Background))),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MuseColors.PrimaryText) }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ArtworkBox(url = album.coverUrl, seed = album.workId, size = 216.dp, cornerRadius = 18.dp)
                Text(album.title, color = MuseColors.PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(listOfNotNull(album.artistName, album.year?.toString()).joinToString(" · "), color = MuseColors.SecondaryText)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MusePrimaryButton(
                        text = "Play",
                        onClick = { if (songs.isNotEmpty()) appState.player.playTracks(songs, 0) },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = { if (songs.isNotEmpty()) appState.player.playTracks(songs.shuffled(), 0) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle", color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        if (isPinned) appState.unpinOffline(bundleKey)
                        else appState.pinOffline(listOf(BatchOfflineManifestItemRequest("album", album.workId, album.mbid)))
                    }) {
                        Icon(if (isPinned) Icons.Rounded.DownloadDone else Icons.Rounded.Download, contentDescription = "Download", tint = if (isPinned) MuseColors.BrandCyan else MuseColors.PrimaryText)
                    }
                }
            }
        }
        itemsIndexed(songs) { idx, t ->
            TrackRow(appState, t) { appState.player.playTracks(songs, idx) }
        }
    }
}

@Composable
private fun PlaylistDetailScreen(appState: MuseAppState, playlist: SyncPlaylistDto, onBack: () -> Unit) {
    val ui by appState.uiState.collectAsState()
    val bundleKey = "playlist:${playlist.id}"
    val isPinned = ui.offlineBundles.any { it.bundleKey == bundleKey }
    val accent = MuseColors.accentFor(playlist.id)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.25f), MuseColors.Background, MuseColors.Background))),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MuseColors.PrimaryText) }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ArtworkBox(url = playlist.coverUrl, seed = playlist.id, size = 196.dp, cornerRadius = 18.dp)
                Text(playlist.title, color = MuseColors.PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MusePrimaryButton(
                        text = "Play Playlist",
                        onClick = { appState.playPlaylist(playlist, 0) },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        if (isPinned) appState.unpinOffline(bundleKey)
                        else appState.pinOffline(listOf(BatchOfflineManifestItemRequest("playlist", playlist.id)))
                    }) {
                        Icon(if (isPinned) Icons.Rounded.DownloadDone else Icons.Rounded.Download, contentDescription = "Download", tint = if (isPinned) MuseColors.BrandCyan else MuseColors.PrimaryText)
                    }
                }
            }
        }
        itemsIndexed(playlist.tracks) { idx, pt ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { appState.playPlaylist(playlist, idx) }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ArtworkBox(url = pt.coverUrl, seed = pt.id, size = 46.dp, cornerRadius = 9.dp)
                Column(Modifier.weight(1f)) {
                    Text(pt.title, color = MuseColors.PrimaryText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(pt.artistName, color = MuseColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (pt.fileId == null) QualityBadgePill("Unowned")
            }
        }
    }
}

@Composable
fun TrackRow(appState: MuseAppState, track: SyncTrackDto, onPlay: () -> Unit) {
    val ui by appState.uiState.collectAsState()
    val audio by appState.player.state.collectAsState()
    val isCur = audio.currentItem?.id == "file:${track.fileId}"
    val liked = track.fileId in ui.likedFileIds
    val downloaded = track.fileId in ui.downloadedFileIds

    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onPlay).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        ArtworkBox(url = track.coverUrl, seed = track.fileId, size = 46.dp, cornerRadius = 9.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (isCur) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MuseColors.BrandCyan, modifier = Modifier.size(14.dp))
                }
                Text(
                    track.title,
                    color = if (isCur) MuseColors.BrandCyan else MuseColors.PrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (downloaded) Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = MuseColors.BrandCyan, modifier = Modifier.size(13.dp))
                Text(track.artistName, color = MuseColors.SecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (track.hiRes || track.lossless) {
                    QualityBadgePill(track.qualityBadge, isHiRes = track.hiRes, isLossless = track.lossless)
                }
            }
        }
        IconButton(onClick = { appState.toggleLike(track) }, modifier = Modifier.size(34.dp)) {
            Icon(
                if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Like",
                tint = if (liked) MuseColors.BrandViolet else Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}
