package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.screens.CamouflageScreen
import com.example.ui.screens.DeepTutorScreen
import com.example.ui.screens.LiveConversationScreen
import com.example.ui.screens.RiskScannerDialog
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.AlphaGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DeepBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ShieldGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppContent(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: MainViewModel) {
  val currentScreen by viewModel.currentScreen.collectAsState()
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val selectedScenario by viewModel.selectedScenario.collectAsState()
  val messages by viewModel.messages.collectAsState()
  val protectedPersons by viewModel.protectedPersons.collectAsState()
  val threats by viewModel.threats.collectAsState()
  val customRules by viewModel.customRules.collectAsState()
  val vocabulary by viewModel.vocabulary.collectAsState()
  val checkpoints by viewModel.checkpoints.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  val isThinking by viewModel.isThinking.collectAsState()
  val thinkingResult by viewModel.thinkingResult.collectAsState()
  val fastLookupResult by viewModel.fastLookupResult.collectAsState()
  val isAnalyzingThreat by viewModel.isAnalyzingThreat.collectAsState()
  val threatAnalysisResult by viewModel.threatAnalysisResult.collectAsState()

  var showRiskScannerDialog by remember { mutableStateOf(false) }

  // Handle back navigation safely
  BackHandler(enabled = currentScreen != Screen.LiveChat && currentScreen != Screen.Camouflage) {
    viewModel.setScreen(Screen.LiveChat)
  }

  // If Camouflage Mode is active, render camouflage screen immediately (Regla 7)
  if (currentScreen == Screen.Camouflage) {
    CamouflageScreen(
      onDeactivate = { viewModel.setScreen(Screen.LiveChat) }
    )
    return
  }

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
          containerColor = DarkSurface,
          titleContentColor = TextPrimary
        ),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .background(ShieldGreen, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "LinguaShield",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              color = TextPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .background(AlphaGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "ALPHA ACTIVE",
                color = AlphaGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
              )
            }
          }
        },
        actions = {
          // Scanner de Riesgos button (Reglas 1 y 6)
          IconButton(
            onClick = { showRiskScannerDialog = true },
            modifier = Modifier.testTag("open_risk_scanner_button")
          ) {
            BadgedBox(
              badge = {
                if (threats.isNotEmpty()) {
                  Badge(containerColor = DangerRed) {
                    Text("${threats.size}", fontSize = 9.sp)
                  }
                }
              }
            ) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Scanner de Riesgos",
                tint = if (threats.isNotEmpty()) DangerRed else TextMuted
              )
            }
          }

          // Emergency Camouflage Mode button (Regla 7: Ocultar ante extraños)
          IconButton(
            onClick = { viewModel.setScreen(Screen.Camouflage) },
            modifier = Modifier.testTag("activate_camouflage_button")
          ) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = "Modo Camuflaje",
              tint = CyberCyan
            )
          }
        }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = DarkSurface,
        tonalElevation = 8.dp
      ) {
        NavigationBarItem(
          selected = currentScreen == Screen.LiveChat,
          onClick = { viewModel.setScreen(Screen.LiveChat) },
          icon = { Icon(Icons.Default.Chat, contentDescription = "Práctica en Vivo") },
          label = { Text("Práctica", fontSize = 10.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.Black,
            selectedTextColor = CyberCyan,
            indicatorColor = CyberCyan,
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted
          )
        )

        NavigationBarItem(
          selected = currentScreen == Screen.DeepTutor,
          onClick = { viewModel.setScreen(Screen.DeepTutor) },
          icon = { Icon(Icons.Default.Psychology, contentDescription = "High Thinking") },
          label = { Text("Tutor High", fontSize = 10.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.Black,
            selectedTextColor = AlphaGold,
            indicatorColor = AlphaGold,
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted
          )
        )

        NavigationBarItem(
          selected = currentScreen == Screen.Rules,
          onClick = { viewModel.setScreen(Screen.Rules) },
          icon = { Icon(Icons.Default.Gavel, contentDescription = "Reglamento") },
          label = { Text("Reglamento", fontSize = 10.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.Black,
            selectedTextColor = CyberCyan,
            indicatorColor = CyberCyan,
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted
          )
        )

        NavigationBarItem(
          selected = currentScreen == Screen.Vault,
          onClick = { viewModel.setScreen(Screen.Vault) },
          icon = {
            BadgedBox(
              badge = {
                val totalItems = protectedPersons.size + threats.size
                if (totalItems > 0) {
                  Badge(containerColor = ShieldGreen) {
                    Text("$totalItems", fontSize = 9.sp, color = Color.Black)
                  }
                }
              }
            ) {
              Icon(Icons.Default.Storage, contentDescription = "Bóveda")
            }
          },
          label = { Text("Bóveda", fontSize = 10.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.Black,
            selectedTextColor = ShieldGreen,
            indicatorColor = ShieldGreen,
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted
          )
        )
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentScreen) {
        Screen.LiveChat -> {
          LiveConversationScreen(
            messages = messages,
            selectedLanguage = selectedLanguage,
            selectedScenario = selectedScenario,
            isLoading = isLoading,
            ttsManager = viewModel.ttsManager,
            speechHelper = viewModel.speechHelper,
            fastLookupResult = fastLookupResult,
            onSendMessage = { viewModel.sendMessage(it) },
            onLanguageChange = { viewModel.setLanguage(it) },
            onScenarioChange = { viewModel.setScenario(it) },
            onFastLookup = { viewModel.runFastLookup(it) },
            onClearChat = { viewModel.clearChat() }
          )
        }

        Screen.DeepTutor -> {
          DeepTutorScreen(
            targetLanguage = selectedLanguage,
            isThinking = isThinking,
            thinkingResult = thinkingResult,
            onRunDeepThinking = { viewModel.runDeepThinking(it) },
            onSpeak = { viewModel.ttsManager.speak(it, selectedLanguage) }
          )
        }

        Screen.Rules -> {
          RulesScreen(
            customRules = customRules,
            onAddRule = { viewModel.addCustomRule(it) },
            onDeleteRule = { viewModel.deleteCustomRule(it) },
            onAuditContradictions = {
              viewModel.runDeepThinking(
                "Realiza una auditoría exhaustiva de nuestro Reglamento de 9 puntos y las reglas adicionales. " +
                  "¿Existe alguna contradicción, posible vacío o conflicto entre ellas o con la realidad de mi protección? Dímelo con Protocolo Alpha."
              )
            },
            isAuditing = isThinking,
            auditResult = thinkingResult
          )
        }

        Screen.Vault -> {
          VaultScreen(
            protectedPersons = protectedPersons,
            threats = threats,
            vocabulary = vocabulary,
            checkpoints = checkpoints,
            onAddPerson = { n, r, p, notes -> viewModel.addProtectedPerson(n, r, p, notes) },
            onDeletePerson = { viewModel.deleteProtectedPerson(it) },
            onDeleteThreat = { viewModel.deleteThreat(it) },
            onAddVocab = { w, ph, tr, ex -> viewModel.addVocabularyItem(w, ph, tr, ex) },
            onDeleteVocab = { viewModel.deleteVocabularyItem(it) },
            onAddCheckpoint = { t, s -> viewModel.createCheckpoint(t, s) },
            onSpeak = { viewModel.ttsManager.speak(it, selectedLanguage) }
          )
        }

        Screen.Camouflage -> {
          // Handled above
        }
      }
    }

    // Risk / Threat Scanner Modal
    RiskScannerDialog(
      isOpen = showRiskScannerDialog,
      isLoading = isAnalyzingThreat,
      analysisResult = threatAnalysisResult,
      onDismiss = { showRiskScannerDialog = false },
      onAnalyze = { viewModel.analyzeThreat(it) }
    )
  }
}
