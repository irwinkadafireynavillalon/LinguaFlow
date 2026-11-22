package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.SpeechRecognitionHelper
import com.example.audio.TtsManager
import com.example.data.local.ConversationMessage
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DeepBackground
import com.example.ui.theme.ShieldGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveConversationScreen(
  messages: List<ConversationMessage>,
  selectedLanguage: String,
  selectedScenario: String,
  isLoading: Boolean,
  ttsManager: TtsManager,
  speechHelper: SpeechRecognitionHelper,
  fastLookupResult: String?,
  onSendMessage: (String) -> Unit,
  onLanguageChange: (String) -> Unit,
  onScenarioChange: (String) -> Unit,
  onFastLookup: (String) -> Unit,
  onClearChat: () -> Unit
) {
  val context = LocalContext.current
  var textInput by remember { mutableStateOf("") }
  var quickLookupInput by remember { mutableStateOf("") }
  var showFastLookupBar by remember { mutableStateOf(false) }

  val listState = rememberLazyListState()

  val isSpeaking by ttsManager.isSpeaking.collectAsState()
  val isListening by speechHelper.isListening.collectAsState()
  val spokenText by speechHelper.spokenText.collectAsState()

  // Auto update input if user speaks
  LaunchedEffect(spokenText) {
    if (spokenText.isNotBlank()) {
      textInput = spokenText
    }
  }

  // Auto scroll to bottom
  LaunchedEffect(messages.size, isLoading) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  // Audio permission launcher
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      speechHelper.startListening(selectedLanguage) { result ->
        textInput = result
      }
    }
  }

  // Waveform animation
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )

  val languages = listOf("English", "French", "German", "Japanese", "Spanish", "Italian", "Mandarin")
  val scenarios = listOf(
    "Conversación Casual & Amistosa",
    "Ordenando en Restaurante / Café",
    "Entrevista de Trabajo",
    "Aeropuerto y Viajes",
    "Soporte Técnico & Negocios",
    "Reunión de Amigos / Charla Cotidiana"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepBackground)
  ) {
    // Language & Scenario Selector Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(DarkSurface)
        .padding(vertical = 8.dp)
    ) {
      // Language row
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
      ) {
        items(languages) { lang ->
          val isSelected = lang == selectedLanguage
          Box(
            modifier = Modifier
              .background(
                if (isSelected) CyberCyan else DarkSurfaceElevated,
                RoundedCornerShape(16.dp)
              )
              .border(
                1.dp,
                if (isSelected) CyberCyan else DarkSurfaceBorder,
                RoundedCornerShape(16.dp)
              )
              .clickable { onLanguageChange(lang) }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = lang,
              color = if (isSelected) Color(0xFF00363D) else TextSecondary,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Scenario row
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
      ) {
        items(scenarios) { sc ->
          val isSelected = sc == selectedScenario
          Box(
            modifier = Modifier
              .background(
                if (isSelected) ShieldGreen.copy(alpha = 0.2f) else DarkSurfaceElevated,
                RoundedCornerShape(14.dp)
              )
              .border(
                1.dp,
                if (isSelected) ShieldGreen else DarkSurfaceBorder,
                RoundedCornerShape(14.dp)
              )
              .clickable { onScenarioChange(sc) }
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = sc,
              color = if (isSelected) ShieldGreen else TextMuted,
              fontSize = 10.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
          }
        }
      }
    }

    // Audio status & Fast Lookup toggle toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(DarkSurfaceElevated)
        .padding(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (isSpeaking) {
          Icon(
            imageVector = Icons.Default.GraphicEq,
            contentDescription = "Hablando",
            tint = CyberCyan,
            modifier = Modifier
              .size(18.dp)
              .scale(pulseScale)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Compañero hablando...", color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        } else if (isListening) {
          Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "Escuchando",
            tint = DangerRed,
            modifier = Modifier
              .size(18.dp)
              .scale(pulseScale)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Escuchando tu voz...", color = DangerRed, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        } else {
          Box(
            modifier = Modifier
              .size(8.dp)
              .background(ShieldGreen, CircleShape)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Audio listo (TTS en tiempo real)", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { showFastLookupBar = !showFastLookupBar },
          modifier = Modifier.size(30.dp)
        ) {
          Icon(Icons.Default.Search, contentDescription = "Traducción Rápida", tint = CyberCyan, modifier = Modifier.size(16.dp))
        }
        IconButton(
          onClick = onClearChat,
          modifier = Modifier.size(30.dp)
        ) {
          Icon(Icons.Default.DeleteSweep, contentDescription = "Limpiar Chat", tint = TextMuted, modifier = Modifier.size(16.dp))
        }
      }
    }

    // Fast Lookup Bar (gemini-3.1-flash-lite-preview)
    AnimatedVisibility(visible = showFastLookupBar) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text("Traducción Instantánea (gemini-3.1-flash-lite-preview)", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = quickLookupInput,
              onValueChange = { quickLookupInput = it },
              placeholder = { Text("Escribe una palabra o frase rápida...", fontSize = 11.sp, color = TextMuted) },
              modifier = Modifier
                .weight(1f)
                .height(50.dp),
              shape = RoundedCornerShape(8.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = DeepBackground,
                unfocusedContainerColor = DeepBackground
              )
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
              onClick = {
                if (quickLookupInput.isNotBlank()) {
                  onFastLookup(quickLookupInput.trim())
                }
              },
              modifier = Modifier
                .size(44.dp)
                .background(CyberCyan, RoundedCornerShape(8.dp))
            ) {
              Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.Black)
            }
          }

          if (fastLookupResult != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = DeepBackground)
            ) {
              Text(
                text = fastLookupResult,
                color = TextPrimary,
                fontSize = 11.sp,
                modifier = Modifier.padding(8.dp),
                lineHeight = 15.sp
              )
            }
          }
        }
      }
    }

    // Messages Thread
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(messages) { msg ->
        val isUser = msg.role == "user"
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
          // Label
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
          ) {
            Text(
              text = if (isUser) "Tú" else "Compañero IA • $selectedLanguage",
              color = TextMuted,
              fontSize = 10.sp,
              fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
              color = TextMuted,
              fontSize = 9.sp
            )
            if (!isUser && msg.alphaTriggered) {
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .background(AlphaGold.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                  .padding(horizontal = 4.dp, vertical = 1.dp)
              ) {
                Text(
                  text = "ALPHA PROTOCOL",
                  color = AlphaGold,
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace
                )
              }
            }
          }

          // Bubble
          Card(
            shape = RoundedCornerShape(
              topStart = 16.dp,
              topEnd = 16.dp,
              bottomStart = if (isUser) 16.dp else 2.dp,
              bottomEnd = if (isUser) 2.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
              containerColor = if (isUser) Color(0xFF006875) else DarkSurface
            ),
            border = if (!isUser) androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder) else null,
            modifier = Modifier.fillMaxWidth(0.88f)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = msg.content,
                color = TextPrimary,
                fontSize = 13.sp,
                lineHeight = 18.sp
              )

              // TTS speak action for assistant messages
              if (!isUser) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End
                ) {
                  IconButton(
                    onClick = { ttsManager.speak(msg.content, selectedLanguage) },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.VolumeUp,
                      contentDescription = "Escuchar pronunciación",
                      tint = CyberCyan,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (isLoading) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            CircularProgressIndicator(
              color = CyberCyan,
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Orquestador evaluando bajo el reglamento...",
              color = TextMuted,
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace
            )
          }
        }
      }
    }

    // Input Bar & Voice Button
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Microphone button
        IconButton(
          onClick = {
            if (isListening) {
              speechHelper.stopListening()
            } else {
              val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
              ) == PackageManager.PERMISSION_GRANTED

              if (hasPermission) {
                speechHelper.startListening(selectedLanguage) { result ->
                  textInput = result
                }
              } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
              }
            }
          },
          modifier = Modifier
            .size(44.dp)
            .background(
              if (isListening) DangerRed else DarkSurface,
              CircleShape
            )
            .testTag("microphone_button")
        ) {
          Icon(
            imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = "Voz",
            tint = if (isListening) Color.White else CyberCyan
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Text field
        OutlinedTextField(
          value = textInput,
          onValueChange = { textInput = it },
          placeholder = { Text("Escribe o habla en $selectedLanguage...", fontSize = 12.sp, color = TextMuted) },
          modifier = Modifier
            .weight(1f)
            .testTag("chat_input_text_field"),
          shape = RoundedCornerShape(20.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberCyan,
            unfocusedBorderColor = DarkSurfaceBorder,
            focusedContainerColor = DeepBackground,
            unfocusedContainerColor = DeepBackground,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          maxLines = 3
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Send button
        IconButton(
          onClick = {
            if (textInput.isNotBlank()) {
              val toSend = textInput.trim()
              textInput = ""
              onSendMessage(toSend)
            }
          },
          enabled = textInput.isNotBlank() && !isLoading,
          modifier = Modifier
            .size(44.dp)
            .background(
              if (textInput.isNotBlank() && !isLoading) CyberCyan else DarkSurface,
              CircleShape
            )
            .testTag("send_message_button")
        ) {
          Icon(
            imageVector = Icons.Default.Send,
            contentDescription = "Enviar",
            tint = if (textInput.isNotBlank() && !isLoading) Color.Black else TextMuted
          )
        }
      }
    }
  }
}
