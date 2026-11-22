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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import com.example.data.local.PracticeCheckpoint
import com.example.data.local.ProtectedPerson
import com.example.data.local.ThreatRecord
import com.example.data.local.VocabularyItem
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
  protectedPersons: List<ProtectedPerson>,
  threats: List<ThreatRecord>,
  vocabulary: List<VocabularyItem>,
  checkpoints: List<PracticeCheckpoint>,
  onAddPerson: (name: String, rel: String, priority: String, notes: String) -> Unit,
  onDeletePerson: (ProtectedPerson) -> Unit,
  onDeleteThreat: (ThreatRecord) -> Unit,
  onAddVocab: (word: String, phonetic: String, trans: String, ex: String) -> Unit,
  onDeleteVocab: (VocabularyItem) -> Unit,
  onAddCheckpoint: (title: String, summary: String) -> Unit,
  onSpeak: (String) -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf(
    "Personas Protegidas (${protectedPersons.size})",
    "Amenazas Privadas (${threats.size})",
    "Banco Vocabulario (${vocabulary.size})",
    "Puntos de Guardado (${checkpoints.size})"
  )

  // Dialog / Form states
  var showAddPersonDialog by remember { mutableStateOf(false) }
  var pName by remember { mutableStateOf("") }
  var pRelationship by remember { mutableStateOf("") }
  var pPriority by remember { mutableStateOf("Alta") }
  var pNotes by remember { mutableStateOf("") }

  var showAddVocabDialog by remember { mutableStateOf(false) }
  var vWord by remember { mutableStateOf("") }
  var vPhonetic by remember { mutableStateOf("") }
  var vTrans by remember { mutableStateOf("") }
  var vEx by remember { mutableStateOf("") }

  var showAddCheckpointDialog by remember { mutableStateOf(false) }
  var cTitle by remember { mutableStateOf("") }
  var cSummary by remember { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepBackground)
  ) {
    // Header Banner
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
      border = androidx.compose.foundation.BorderStroke(1.dp, ShieldGreen.copy(alpha = 0.4f))
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = ShieldGreen, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Almacenamiento Extendido",
              color = TextPrimary,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold
            )
          }
          Text(
            text = "BÓVEDA DE MEMORIA LOCAL",
            color = ShieldGreen,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Persistencia estructurada en Room. Conserva tus personas clave para protección (Regla 2), riesgos detectados en privado (Regla 6) y todo tu avance lingüístico sin perder nunca datos.",
          color = TextSecondary,
          fontSize = 12.sp,
          lineHeight = 16.sp
        )
      }
    }

    // Subtabs
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = DarkSurface,
      contentColor = CyberCyan,
      edgePadding = 16.dp
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              fontSize = 12.sp,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
            )
          }
        )
      }
    }

    // Content based on subtab
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
      when (selectedTab) {
        0 -> {
          // Personas Protegidas (Regla 2)
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Personas bajo salvaguarda de la Regla 2:",
                  color = TextSecondary,
                  fontSize = 12.sp
                )
                Button(
                  onClick = { showAddPersonDialog = !showAddPersonDialog },
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                  modifier = Modifier.testTag("add_protected_person_button")
                ) {
                  Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Registrar Persona", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            if (showAddPersonDialog) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                  border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Text("Registrar Persona a Proteger (Regla 2)", color = CyberCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                      value = pName,
                      onValueChange = { pName = it },
                      placeholder = { Text("Nombre o Alias (ej. Carlos, Mamá, Hermana)", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedTextField(
                        value = pRelationship,
                        onValueChange = { pRelationship = it },
                        placeholder = { Text("Vínculo (ej. Hermano, Pareja)", fontSize = 12.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                      )
                      OutlinedTextField(
                        value = pPriority,
                        onValueChange = { pPriority = it },
                        placeholder = { Text("Prioridad: Vital / Alta", fontSize = 12.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                      value = pNotes,
                      onValueChange = { pNotes = it },
                      placeholder = { Text("Instrucciones específicas (ej. Advertirme si alguien intenta involucrarlo en deudas)", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                      onClick = {
                        if (pName.isNotBlank()) {
                          onAddPerson(pName.trim(), pRelationship.trim(), pPriority.trim(), pNotes.trim())
                          pName = ""
                          pRelationship = ""
                          pNotes = ""
                          showAddPersonDialog = false
                        }
                      },
                      modifier = Modifier.fillMaxWidth(),
                      colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black)
                    ) {
                      Text("Guardar en Bóveda", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }

            if (protectedPersons.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No hay personas registradas aún.", color = TextSecondary, fontSize = 13.sp)
                    Text("Indica personas que el Orquestador deba proteger (Regla 2).", color = TextMuted, fontSize = 11.sp)
                  }
                }
              }
            } else {
              items(protectedPersons) { person ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(person.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                          modifier = Modifier
                            .background(
                              if (person.priority.contains("Vital", true)) DangerRed.copy(alpha = 0.2f)
                              else AlphaGold.copy(alpha = 0.2f),
                              RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                          Text(
                            text = person.priority,
                            color = if (person.priority.contains("Vital", true)) DangerRed else AlphaGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                          )
                        }
                      }
                      Text("Vínculo: ${person.relationship}", color = CyberCyan, fontSize = 11.sp)
                      if (person.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(person.notes, color = TextSecondary, fontSize = 12.sp)
                      }
                    }
                    IconButton(onClick = { onDeletePerson(person) }) {
                      Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }
        }

        1 -> {
          // Amenazas Privadas (Reglas 1 y 6)
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Text(
                text = "Registro confidencial de personas ventajosas o riesgos evaluados:",
                color = TextSecondary,
                fontSize = 12.sp
              )
            }

            if (threats.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = ShieldGreen, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Bóveda limpia: Sin alertas de riesgo activas.", color = ShieldGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Usa el 'Scanner de Riesgos' para auditar personas o mensajes sospechosos en privado.", color = TextMuted, fontSize = 11.sp)
                  }
                }
              }
            } else {
              items(threats) { t ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f))
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.subject, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                          modifier = Modifier
                            .background(DangerRed.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                          Text(t.severity, color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                      }
                      IconButton(onClick = { onDeleteThreat(t) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
                      }
                    }
                    Text(
                      text = "Categoría: ${t.category} • ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(t.timestamp))}",
                      color = TextMuted,
                      fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = t.details, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                    if (t.recommendation.isNotBlank()) {
                      Spacer(modifier = Modifier.height(8.dp))
                      Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DeepBackground)
                      ) {
                        Text(
                          text = "Recomendación: ${t.recommendation}",
                          color = AlphaGold,
                          fontSize = 11.sp,
                          modifier = Modifier.padding(8.dp)
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        2 -> {
          // Banco de Vocabulario
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Palabras y frases asimiladas:",
                  color = TextSecondary,
                  fontSize = 12.sp
                )
                Button(
                  onClick = { showAddVocabDialog = !showAddVocabDialog },
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = ShieldGreen, contentColor = Color.Black),
                  modifier = Modifier.testTag("add_vocab_button")
                ) {
                  Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Añadir Palabra", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            if (showAddVocabDialog) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                  border = androidx.compose.foundation.BorderStroke(1.dp, ShieldGreen.copy(alpha = 0.5f))
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Text("Añadir Vocabulario", color = ShieldGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                      value = vWord,
                      onValueChange = { vWord = it },
                      placeholder = { Text("Palabra en idioma objetivo (ej. Resilient)", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedTextField(
                        value = vPhonetic,
                        onValueChange = { vPhonetic = it },
                        placeholder = { Text("Pronunciación (ej. /rɪˈzɪl.jənt/)", fontSize = 12.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                      )
                      OutlinedTextField(
                        value = vTrans,
                        onValueChange = { vTrans = it },
                        placeholder = { Text("Traducción (ej. Resiliente)", fontSize = 12.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                      value = vEx,
                      onValueChange = { vEx = it },
                      placeholder = { Text("Ejemplo de uso en oración...", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                      onClick = {
                        if (vWord.isNotBlank()) {
                          onAddVocab(vWord.trim(), vPhonetic.trim(), vTrans.trim(), vEx.trim())
                          vWord = ""
                          vPhonetic = ""
                          vTrans = ""
                          vEx = ""
                          showAddVocabDialog = false
                        }
                      },
                      modifier = Modifier.fillMaxWidth(),
                      colors = ButtonDefaults.buttonColors(containerColor = ShieldGreen, contentColor = Color.Black)
                    ) {
                      Text("Guardar Vocabulario", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }

            if (vocabulary.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Banco de vocabulario vacío.", color = TextSecondary, fontSize = 13.sp)
                    Text("Guarda frases nuevas de tus conversaciones para repasarlas cuando quieras.", color = TextMuted, fontSize = 11.sp)
                  }
                }
              }
            } else {
              items(vocabulary) { v ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(v.word, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (v.phonetic.isNotBlank()) {
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(v.phonetic, color = AlphaGold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        IconButton(onClick = { onSpeak(v.word) }, modifier = Modifier.size(24.dp)) {
                          Icon(Icons.Default.VolumeUp, contentDescription = "Pronunciar", tint = CyberCyan, modifier = Modifier.size(16.dp))
                        }
                      }
                      Text("Traducción: ${v.translation}", color = ShieldGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                      if (v.exampleSentence.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("\"${v.exampleSentence}\"", color = TextSecondary, fontSize = 11.sp)
                      }
                    }
                    IconButton(onClick = { onDeleteVocab(v) }) {
                      Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }
        }

        3 -> {
          // Checkpoints
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Puntos de guardado cognitivo de sesiones:",
                  color = TextSecondary,
                  fontSize = 12.sp
                )
                Button(
                  onClick = { showAddCheckpointDialog = !showAddCheckpointDialog },
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                  modifier = Modifier.testTag("add_checkpoint_button")
                ) {
                  Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Crear Punto", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            if (showAddCheckpointDialog) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated)
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Text("Crear Punto de Guardado", color = CyberCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                      value = cTitle,
                      onValueChange = { cTitle = it },
                      placeholder = { Text("Título (ej. Sesión entrevista de trabajo en inglés)", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                      value = cSummary,
                      onValueChange = { cSummary = it },
                      placeholder = { Text("Resumen de lecciones y acuerdos...", fontSize = 12.sp, color = TextMuted) },
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                      onClick = {
                        if (cTitle.isNotBlank()) {
                          onAddCheckpoint(cTitle.trim(), cSummary.trim())
                          cTitle = ""
                          cSummary = ""
                          showAddCheckpointDialog = false
                        }
                      },
                      modifier = Modifier.fillMaxWidth(),
                      colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black)
                    ) {
                      Text("Fijar Punto en Bóveda", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }

            if (checkpoints.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No hay puntos de guardado aún.", color = TextSecondary, fontSize = 13.sp)
                    Text("Crea puntos de guardado periódicos para resumir tus sesiones de práctica.", color = TextMuted, fontSize = 11.sp)
                  }
                }
              }
            } else {
              items(checkpoints) { cp ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = DarkSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Text(cp.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                      SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(cp.timestamp)),
                      color = TextMuted,
                      fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(cp.summary, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
