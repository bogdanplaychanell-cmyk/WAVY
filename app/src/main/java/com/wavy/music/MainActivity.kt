package com.wavy.music

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WavyApp() }
    }
}

private val WavyBackground = Color(0xFF090B10)
private val WavySurface = Color(0xFF171B25)
private val WavyAccent = Color(0xFF8B7CFF)

private data class Track(
    val id: Long,
    val name: String,
    val artist: String,
    val album: String,
    val artwork: String,
    val previewUrl: String,
    val storeUrl: String
)

@Composable
private fun WavyApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var isSearching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Найди любимую музыку в интернете") }
    var currentTrack by remember { mutableStateOf<Track?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    fun searchMusic() {
        val term = query.trim()
        if (term.isEmpty()) {
            message = "Введи название песни или исполнителя"
            return
        }
        isSearching = true
        message = "Ищем музыку…"
        Thread {
            try {
                val encoded = URLEncoder.encode(term, "UTF-8")
                val connection = (URL("https://itunes.apple.com/search?term=$encoded&entity=song&limit=30").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("User-Agent", "WAVY-Android")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val json = JSONObject(body)
                val array = json.getJSONArray("results")
                val found = buildList {
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        val preview = item.optString("previewUrl")
                        if (preview.isNotBlank()) {
                            add(
                                Track(
                                    id = item.optLong("trackId", i.toLong()),
                                    name = item.optString("trackName", "Без названия"),
                                    artist = item.optString("artistName", "Неизвестный исполнитель"),
                                    album = item.optString("collectionName", ""),
                                    artwork = item.optString("artworkUrl100").replace("100x100", "300x300"),
                                    previewUrl = preview,
                                    storeUrl = item.optString("trackViewUrl")
                                )
                            )
                        }
                    }
                }
                Handler(Looper.getMainLooper()).post {
                    tracks = found
                    isSearching = false
                    message = if (found.isEmpty()) "Ничего не найдено. Попробуй другой запрос." else "Найдено: ${found.size}. Доступны ознакомительные фрагменты."
                }
            } catch (_: Exception) {
                Handler(Looper.getMainLooper()).post {
                    isSearching = false
                    message = "Не удалось выполнить поиск. Проверь интернет и попробуй ещё раз."
                }
            }
        }.start()
    }

    fun playTrack(track: Track) {
        player?.release()
        player = null
        currentTrack = track
        isPlaying = false
        message = "Загружаем фрагмент…"
        try {
            val newPlayer = MediaPlayer()
            player = newPlayer
            newPlayer.setOnPreparedListener {
                it.start()
                isPlaying = true
                message = "Играет ознакомительный фрагмент"
            }
            newPlayer.setOnCompletionListener {
                isPlaying = false
                message = "Фрагмент завершён"
            }
            newPlayer.setOnErrorListener { _, _, _ ->
                isPlaying = false
                message = "Не удалось воспроизвести фрагмент"
                true
            }
            newPlayer.setDataSource(track.previewUrl)
            newPlayer.prepareAsync()
        } catch (_: Exception) {
            message = "Ошибка запуска воспроизведения"
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = WavyBackground) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("WAVY", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text("MUSIC", color = WavyAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(22.dp))
                Text("Музыка без границ.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Ищи треки по всему каталогу.", color = Color.LightGray, fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Песня или исполнитель") },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = WavyAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = WavyAccent,
                            unfocusedLabelColor = Color.LightGray
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { searchMusic() },
                        enabled = !isSearching,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WavyAccent),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Искать")
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (isSearching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = WavyAccent)
                }
                Text(message, color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                currentTrack?.let { track ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(WavySurface, RoundedCornerShape(16.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(model = track.artwork, contentDescription = null, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(track.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(track.artist, color = Color.LightGray, fontSize = 12.sp, maxLines = 1)
                        }
                        IconButton(onClick = {
                            val p = player
                            if (p != null) {
                                if (isPlaying) {
                                    p.pause()
                                    isPlaying = false
                                } else {
                                    p.start()
                                    isPlaying = true
                                }
                            }
                        }) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Пауза или играть", tint = WavyAccent)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tracks, key = { it.id }) { track ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(WavySurface, RoundedCornerShape(16.dp))
                                .clickable { playTrack(track) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(model = track.artwork, contentDescription = "Обложка ${track.album}", modifier = Modifier.size(58.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(track.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(track.artist, color = Color.LightGray, fontSize = 12.sp, maxLines = 1)
                                if (track.album.isNotBlank()) Text(track.album, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "Слушать фрагмент", tint = WavyAccent)
                        }
                    }
                }
                Text(
                    "Поиск: Apple Music/iTunes • Фрагменты до 30 секунд",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
                )
            }
        }
    }
}
