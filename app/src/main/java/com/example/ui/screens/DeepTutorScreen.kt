package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DeepBackground
import com.example.ui.theme.ShieldGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DeepTutorScreen(
  targetLanguage: String,
  isThinking: Boolean,
  thinkingResult: String?,
  onRunDeepThinking: (String) -> Unit,
  onSpeak: (String) -> Unit
) {
  var inputQuery by remember { mutableStateOf("") }

  val sampleQueries = listOf(
    "Explícame a fondo las diferencias entre 'will' y 'going to' con ejemplos sutiles",
    "¿Cómo sueno más natural y menos acartonado en una reunión de trabajo?",
    "Desglosa los matices emocionales y culturales de esta expresión idiomática",
    "Audita mi párrafo y explícame por qué ciertas preposiciones son obligatorias"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepBackground)
      .padding(16.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
      border = androidx.compose.foundation.BorderStroke(1.dp, AlphaGold.copy(alpha = 0.4f))
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Psychology, contentDescription = null, tint = AlphaGold, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Tutor de Razonamiento Profundo",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "gemini-3.1-pro-preview • High Thinking",
                color = AlphaGold,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
              )
            }
          }
          Box(
            modifier = Modifier
              .background(AlphaGold.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = targetLanguage.uppercase(),
              color = AlphaGold,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Modo de pensamiento avanzado (ThinkingLevel.HIGH). Desglosa estructuras gramaticales complejas, dudas idiomáticas profundas y matices culturales con rigor analítico y Protocolo Alpha.",
          color = TextSecondary,
          fontSize = 12.sp,
          lineHeight = 16.sp
        )
      }
    }

    // Input card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurface),
      border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text(
          text = "Plantea tu duda o texto complejo:",
          color = TextPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = inputQuery,
          onValueChange = { inputQuery = it },
          placeholder = { Text("Escribe tu consulta gramatical, párrafo a diseccionar o frase con dudas...", fontSize = 12.sp, color = TextMuted) },
          modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .testTag("deep_thinking_input"),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AlphaGold,
            unfocusedBorderColor = DarkSurfaceBorder,
            focusedContainerColor = DeepBackground,
            unfocusedContainerColor = DeepBackground,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          )
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = { onRunDeepThinking(inputQuery) },
          enabled = inputQuery.isNotBlank() && !isThinking,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("start_deep_thinking_button"),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = AlphaGold, contentColor = Color(0xFF332000))
        ) {
          if (isThinking) {
            CircularProgressIndicator(color = Color(0xFF332000), modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Razonando en Modo High Thinking...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          } else {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ejecutar Razonamiento Profundo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Sample prompt chips
    Column {
      Text(
        text = "Consultas de Alta Complejidad Sugeridas:",
        color = TextMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold
      )
      Spacer(modifier = Modifier.height(6.dp))
      sampleQueries.forEach { q ->
        Button(
          onClick = {
            inputQuery = q
            onRunDeepThinking(q)
          },
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
          shape = RoundedCornerShape(8.dp),
          colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = TextSecondary),
          border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AlphaGold, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = q, fontSize = 11.sp, maxLines = 1)
          }
        }
      }
    }

    // Thinking Result Card
    if (thinkingResult != null) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlphaGold.copy(alpha = 0.5f))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Psychology, contentDescription = null, tint = AlphaGold, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "ANÁLISIS PROFUNDO FINALIZADO",
                color = AlphaGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
              )
            }
            IconButton(onClick = { onSpeak(thinkingResult) }) {
              Icon(Icons.Default.VolumeUp, contentDescription = "Escuchar", tint = CyberCyan, modifier = Modifier.size(20.dp))
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = thinkingResult,
            color = TextPrimary,
            fontSize = 13.sp,
            lineHeight = 20.sp
          )
        }
      }
    }
  }
}
