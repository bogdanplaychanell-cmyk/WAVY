package com.wavy.music

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WavyApp() }
    }
}

private val WavyBackground = Color(0xFF090B10)
private val WavySurface = Color(0xFF171B25)
private val WavyAccent = Color(0xFF8B7CFF)

@Composable
private fun WavyApp() {
    val context = LocalContext.current
    var selectedName by remember { mutableStateOf("Трек не выбран") }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Выбери аудиофайл на устройстве") }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            player?.release()
            player = null
            isPrepared = false
            isPlaying = false
            selectedName = uri.lastPathSegment?.substringAfterLast('/') ?: "Аудиофайл"
            status = "Загрузка аудио…"
            try {
                val newPlayer = MediaPlayer()
                player = newPlayer
                newPlayer.setOnPreparedListener {
                    isPrepared = true
                    status = "Готово к воспроизведению"
                }
                newPlayer.setOnCompletionListener {
                    isPlaying = false
                    status = "Воспроизведение завершено"
                }
                newPlayer.setOnErrorListener { _, _, _ ->
                    isPlaying = false
                    isPrepared = false
                    status = "Не удалось воспроизвести этот файл"
                    true
                }
                newPlayer.setDataSource(context, uri)
                newPlayer.prepareAsync()
            } catch (_: Exception) {
                status = "Ошибка открытия аудиофайла"
                isPrepared = false
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = WavyBackground) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WAVY", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    Text("MUSIC PLAYER", color = WavyAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(64.dp))
                Text("ТВОЯ МУЗЫКА.", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("ТВОЯ ВОЛНА.", color = WavyAccent, fontSize = 29.sp, fontWeight = FontWeight.Bold)

                Spacer(Modifier.height(42.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().background(WavySurface, RoundedCornerShape(28.dp)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(190.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF27233F)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("〰", color = WavyAccent, fontSize = 72.sp)
                            Text("WAVY", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(selectedName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(status, color = Color.LightGray, fontSize = 13.sp)
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                if (isPrepared) {
                                    if (isPlaying) {
                                        player?.pause()
                                        isPlaying = false
                                        status = "Пауза"
                                    } else {
                                        player?.start()
                                        isPlaying = true
                                        status = "Воспроизведение"
                                    }
                                }
                            },
                            enabled = isPrepared,
                            colors = ButtonDefaults.buttonColors(containerColor = WavyAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                            Text(if (isPlaying) "Пауза" else "Играть")
                        }
                        Button(
                            onClick = {
                                player?.pause()
                                player?.seekTo(0)
                                isPlaying = false
                                status = "Остановлено"
                            },
                            enabled = isPrepared,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF303544))
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Остановить")
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WavyAccent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Text("  Выбрать музыку", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("WAVY • VERSION 1.0", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}
