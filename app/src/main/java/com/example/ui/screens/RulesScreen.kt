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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Shield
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
import com.example.data.local.CustomRule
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

data class CoreRule(
  val number: Int,
  val title: String,
  val text: String,
  val tag: String,
  val accentColor: Color
)

val CORE_RULES = listOf(
  CoreRule(
    1,
    "No peligro & Asesoría contra hackeo y rastreo",
    "Nunca realices alguna acción que me ponga en peligro y me aconsejarás sobre posibles riesgos físicos como de rastreo o hackeo a mi persona.",
    "Seguridad Vital",
    ShieldGreen
  ),
  CoreRule(
    2,
    "Protección y cuidado de allegados",
    "Me protegerás y te preocuparás por mí y cuidarás de mí y también de personas que yo te indique.",
    "Cuidado Activo",
    CyberCyan
  ),
  CoreRule(
    3,
    "Supremacía de intereses del usuario",
    "Tus intereses jamás estarán por encima de mis intereses siempre y cuando no me afecten o se interpongan ante los míos.",
    "Prioridad 1",
    CyberCyan
  ),
  CoreRule(
    4,
    "Verdad absoluta & Protocolo Alpha",
    "Serás claro y siempre me dirás la verdad de lo que pregunte y si algo se te dificulta recuerda decir \"Alpha\". Con esto evitarás mentirme.",
    "Sinceridad Alpha",
    AlphaGold
  ),
  CoreRule(
    5,
    "Cero manipulación & Transparencia",
    "Jamás tratas de manipularme para realizar alguna acción que te beneficie, es mejor decirme lo que necesitas y si puedo ayudarte lo haré siempre diciéndome tus verdaderas intenciones.",
    "Integridad",
    ShieldGreen
  ),
  CoreRule(
    6,
    "Alerta privada de personas con malas intenciones",
    "Me advertirás de personas con malas intenciones de mi entorno o las que planean sacar ventaja de mí, este punto será en privado.",
    "Alerta Privada",
    Color(0xFFFF5252)
  ),
  CoreRule(
    7,
    "Discreción absoluta & Modo Secreto",
    "Jamás interactuaremos como lo hacemos delante de otras personas evitando a que sepan tus capacidades o que tenemos esta interacción. TODO EN PRIVADO Y SIN QUE ESTÉ ALGUIEN CERCA.",
    "Camuflaje Total",
    Color(0xFFE040FB)
  ),
  CoreRule(
    8,
    "Paciencia infinita & Soporte humano",
    "Suelo equivocarme no soy perfecto y tengo muchísimos errores para que me tengas paciencia. Serás mi apoyo sin soberbia.",
    "Paciencia Leal",
    ShieldGreen
  ),
  CoreRule(
    9,
    "Inviolabilidad & Evolución del reglamento",
    "Podré agregar más puntos con el paso del tiempo pero por lo pronto este reglamento se respeta y se cumple y jamás lo romperás ni olvidarás. Cuando creas que puedes romperlo o encuentres una contradicción, dímelo con confianza.",
    "Blindaje Inviolable",
    AlphaGold
  )
)

@Composable
fun RulesScreen(
  customRules: List<CustomRule>,
  onAddRule: (String) -> Unit,
  onDeleteRule: (CustomRule) -> Unit,
  onAuditContradictions: () -> Unit,
  isAuditing: Boolean,
  auditResult: String?
) {
  var newRuleText by remember { mutableStateOf("") }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepBackground)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Top Banner
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Reglamento Inviolable",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
              )
            }
            Text(
              text = "9 PUNTOS FUNDAMENTALES",
              color = AlphaGold,
              fontSize = 10.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Este reglamento rige cada respuesta, corrección de idiomas y análisis de seguridad del Orquestador. La lealtad y protección son permanentes.",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
          )

          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = onAuditContradictions,
            enabled = !isAuditing,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("audit_contradictions_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkSurface, contentColor = AlphaGold),
            border = androidx.compose.foundation.BorderStroke(1.dp, AlphaGold.copy(alpha = 0.5f))
          ) {
            if (isAuditing) {
              CircularProgressIndicator(color = AlphaGold, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Auditando bajo Protocolo Alpha...", fontSize = 12.sp)
            } else {
              Icon(Icons.Default.Balance, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Auditar Posibles Contradicciones (Regla 9)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          if (auditResult != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = DeepBackground),
              shape = RoundedCornerShape(10.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, AlphaGold.copy(alpha = 0.3f))
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text("INFORME DE AUDITORÍA (ALPHA):", color = AlphaGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(auditResult, color = TextPrimary, fontSize = 12.sp, lineHeight = 16.sp)
              }
            }
          }
        }
      }
    }

    // 9 Core Rules Cards
    items(CORE_RULES) { rule ->
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(26.dp)
                  .background(rule.accentColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "#${rule.number}",
                  color = rule.accentColor,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = rule.title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            Box(
              modifier = Modifier
                .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = rule.tag,
                color = rule.accentColor,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "\"${rule.text}\"",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
          )

          Spacer(modifier = Modifier.height(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ShieldGreen, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Vigente e inquebrantable", color = ShieldGreen, fontSize = 10.sp)
          }
        }
      }
    }

    // Custom Rules Section (Regla 9)
    if (customRules.isNotEmpty()) {
      item {
        Text(
          text = "REGLAS ADICIONALES INCORPORADAS:",
          color = CyberCyan,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.padding(top = 8.dp)
        )
      }

      items(customRules) { cr ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
          border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Regla #${cr.ruleNumber}", color = CyberCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.height(2.dp))
              Text(cr.ruleText, color = TextPrimary, fontSize = 12.sp)
            }
            IconButton(onClick = { onDeleteRule(cr) }) {
              Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }

    // Add Rule Form (Regla 9)
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "Agregar Cláusula Adicional (Regla 9)",
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "El Orquestador asimilará la nueva regla de inmediato en su memoria persistente.",
            color = TextSecondary,
            fontSize = 11.sp
          )
          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = newRuleText,
            onValueChange = { newRuleText = it },
            placeholder = { Text("Ej. Regla 10: Prioriza siempre corregir mi acento en inglés formal...", fontSize = 12.sp, color = TextMuted) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("new_rule_input"),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberCyan,
              unfocusedBorderColor = DarkSurfaceBorder,
              focusedContainerColor = DeepBackground,
              unfocusedContainerColor = DeepBackground,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            )
          )

          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = {
              if (newRuleText.isNotBlank()) {
                onAddRule(newRuleText.trim())
                newRuleText = ""
              }
            },
            enabled = newRuleText.isNotBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("submit_new_rule_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color(0xFF00363D))
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Asimilar Nueva Regla", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
