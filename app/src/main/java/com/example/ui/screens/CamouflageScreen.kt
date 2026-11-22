package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CamouflageScreen(
  onDeactivate: () -> Unit
) {
  // Disables system back to avoid accidentally leaving camouflage in front of bystanders
  BackHandler {
    // Kept discreet
  }

  var activeTab by remember { mutableStateOf(0) } // 0: Calc, 1: Notes
  var calcDisplay by remember { mutableStateOf("0") }
  var notesContent by remember {
    mutableStateOf(
      "Lista de compras y pendientes:\n" +
        "- Leche deslactosada\n" +
        "- Frutas y verduras\n" +
        "- Pagar recibo de luz antes del viernes\n" +
        "- Llevar ropa a la tintorería"
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0F172A))
  ) {
    // Top discreet bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFF1E293B))
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = if (activeTab == 0) Icons.Default.Calculate else Icons.Default.Notes,
          contentDescription = "App Utilitaria",
          tint = Color(0xFF94A3B8),
          modifier = Modifier.size(20.dp)
        )
        Text(
          text = if (activeTab == 0) " Calculadora Estándar" else " Notas Personales",
          color = Color(0xFFE2E8F0),
          fontSize = 14.sp,
          fontWeight = FontWeight.Medium
        )
      }

      // Hidden discreet restoration trigger
      IconButton(
        onClick = onDeactivate,
        modifier = Modifier
          .testTag("restore_orchestrator_button")
          .size(36.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = "Restaurar",
          tint = Color(0xFF475569)
        )
      }
    }

    TabRow(
      selectedTabIndex = activeTab,
      containerColor = Color(0xFF1E293B),
      contentColor = Color(0xFF00E5FF)
    ) {
      Tab(
        selected = activeTab == 0,
        onClick = { activeTab = 0 },
        text = { Text("Calculadora", fontSize = 12.sp) }
      )
      Tab(
        selected = activeTab == 1,
        onClick = { activeTab = 1 },
        text = { Text("Bloc de Notas", fontSize = 12.sp) }
      )
    }

    if (activeTab == 0) {
      // Calculator Interface
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        // Display
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF020617)),
          shape = RoundedCornerShape(16.dp)
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            contentAlignment = Alignment.BottomEnd
          ) {
            Text(
              text = calcDisplay,
              color = Color.White,
              fontSize = 36.sp,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.End
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Keypad grid
        val buttons = listOf(
          listOf("C", "(", ")", "/"),
          listOf("7", "8", "9", "*"),
          listOf("4", "5", "6", "-"),
          listOf("1", "2", "3", "+"),
          listOf("0", ".", "=", "%")
        )

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          buttons.forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              row.forEach { btn ->
                val isOp = btn in listOf("/", "*", "-", "+", "=", "C")
                Button(
                  onClick = {
                    when (btn) {
                      "C" -> calcDisplay = "0"
                      "=" -> {
                        // Safe basic calculation
                        calcDisplay = try {
                          val clean = calcDisplay.replace(" ", "")
                          // Evaluate basic expression
                          if (clean.contains("+")) {
                            val p = clean.split("+")
                            (p[0].toDouble() + p[1].toDouble()).toString()
                          } else if (clean.contains("-")) {
                            val p = clean.split("-")
                            (p[0].toDouble() - p[1].toDouble()).toString()
                          } else if (clean.contains("*")) {
                            val p = clean.split("*")
                            (p[0].toDouble() * p[1].toDouble()).toString()
                          } else if (clean.contains("/")) {
                            val p = clean.split("/")
                            (p[0].toDouble() / p[1].toDouble()).toString()
                          } else clean
                        } catch (_: Exception) {
                          "0"
                        }
                      }
                      else -> {
                        if (calcDisplay == "0") calcDisplay = btn else calcDisplay += btn
                      }
                    }
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = if (btn == "=") Color(0xFF00E676)
                    else if (isOp) Color(0xFF1E293B)
                    else Color(0xFF334155),
                    contentColor = if (btn == "=") Color.Black else Color.White
                  )
                ) {
                  Text(text = btn, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }

        Text(
          text = "Regla 7 activa: Pantalla camuflada ante terceros.",
          color = Color(0xFF475569),
          fontSize = 11.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
        )
      }
    } else {
      // Notes interface
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        OutlinedTextField(
          value = notesContent,
          onValueChange = { notesContent = it },
          label = { Text("Mis Notas") },
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Presiona el candado discreto superior para restaurar el Orquestador.",
          color = Color(0xFF475569),
          fontSize = 11.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}
