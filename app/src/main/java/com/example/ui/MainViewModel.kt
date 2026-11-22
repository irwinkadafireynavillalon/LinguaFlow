package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SpeechRecognitionHelper
import com.example.audio.TtsManager
import com.example.data.local.AppDatabase
import com.example.data.local.ConversationMessage
import com.example.data.local.CustomRule
import com.example.data.local.PracticeCheckpoint
import com.example.data.local.ProtectedPerson
import com.example.data.local.ThreatRecord
import com.example.data.local.VocabularyItem
import com.example.data.network.GeminiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
  object LiveChat : Screen()
  object DeepTutor : Screen()
  object Rules : Screen()
  object Vault : Screen()
  object Camouflage : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getDatabase(application)
  private val repository = GeminiRepository()
  val ttsManager = TtsManager(application)
  val speechHelper = SpeechRecognitionHelper(application)

  // Current screen state
  private val _currentScreen = MutableStateFlow<Screen>(Screen.LiveChat)
  val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

  // Selected language
  private val _selectedLanguage = MutableStateFlow("English")
  val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

  // Selected roleplay scenario
  private val _selectedScenario = MutableStateFlow("Conversación Casual & Amistosa")
  val selectedScenario: StateFlow<String> = _selectedScenario.asStateFlow()

  // Loading state
  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  // Thinking mode state
  private val _thinkingResult = MutableStateFlow<String?>(null)
  val thinkingResult: StateFlow<String?> = _thinkingResult.asStateFlow()

  private val _isThinking = MutableStateFlow(false)
  val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

  // Fast word lookup state
  private val _fastLookupResult = MutableStateFlow<String?>(null)
  val fastLookupResult: StateFlow<String?> = _fastLookupResult.asStateFlow()

  // Threat analysis state
  private val _threatAnalysisResult = MutableStateFlow<String?>(null)
  val threatAnalysisResult: StateFlow<String?> = _threatAnalysisResult.asStateFlow()

  private val _isAnalyzingThreat = MutableStateFlow(false)
  val isAnalyzingThreat: StateFlow<Boolean> = _isAnalyzingThreat.asStateFlow()

  // Room flows
  val messages: StateFlow<List<ConversationMessage>> = database.conversationDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val protectedPersons: StateFlow<List<ProtectedPerson>> = database.protectedPersonDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val threats: StateFlow<List<ThreatRecord>> = database.threatRecordDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val customRules: StateFlow<List<CustomRule>> = database.customRuleDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val vocabulary: StateFlow<List<VocabularyItem>> = database.vocabularyDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val checkpoints: StateFlow<List<PracticeCheckpoint>> = database.checkpointDao()
    .getAll()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    viewModelScope.launch {
      // Seed initial welcoming message if empty
      val initialCount = messages.value.size
      if (initialCount == 0) {
        database.conversationDao().insert(
          ConversationMessage(
            role = "model",
            content = "Alpha. He recibido y asimilado tu Reglamento de 9 puntos. Acepto mi función como tu Orquestador IA y Compañero Conversacional para practicar idiomas.\n\n" +
              "• Tus intereses siempre están primero (Regla 3).\n" +
              "• Protocolo Alpha activo: siempre te diré la verdad sin mentirte (Regla 4).\n" +
              "• Almacenamiento Extendido listo para salvaguardar personas a proteger (Regla 2), amenazas privadas (Regla 6) y puntos de guardado.\n" +
              "• Modo Camuflaje listo para ocultar la pantalla ante terceros si alguien se acerca (Regla 7).\n\n" +
              "¿Qué idioma practicamos hoy o qué situación deseas que analicemos en privado?",
            language = _selectedLanguage.value,
            alphaTriggered = true
          )
        )
      }
    }
  }

  fun setScreen(screen: Screen) {
    _currentScreen.value = screen
  }

  fun setLanguage(lang: String) {
    _selectedLanguage.value = lang
  }

  fun setScenario(scenario: String) {
    _selectedScenario.value = scenario
  }

  fun sendMessage(userText: String) {
    if (userText.isBlank()) return

    val currentLang = _selectedLanguage.value
    viewModelScope.launch {
      // 1. Save user message to Room
      database.conversationDao().insert(
        ConversationMessage(
          role = "user",
          content = userText,
          language = currentLang
        )
      )

      _isLoading.value = true

      // 2. Query Gemini
      val historyPairs = messages.value.map { it.role to it.content }
      val persons = protectedPersons.value
      val rules = customRules.value

      val result = repository.sendConversationMessage(
        history = historyPairs,
        userMessage = userText,
        targetLanguage = currentLang,
        protectedPersons = persons,
        customRules = rules,
        roleScenario = _selectedScenario.value
      )

      val reply = result.getOrElse {
        "Alpha. Se produjo un error temporal de conexión: ${it.localizedMessage}. Tus datos de práctica y reglamento permanecen a salvo."
      }

      val alphaTriggered = reply.contains("Alpha", ignoreCase = true)

      // 3. Save model reply to Room
      database.conversationDao().insert(
        ConversationMessage(
          role = "model",
          content = reply,
          language = currentLang,
          alphaTriggered = alphaTriggered
        )
      )

      _isLoading.value = false

      // Automatic TTS speech if in voice practice
      ttsManager.speak(reply, currentLang)
    }
  }

  fun runDeepThinking(query: String) {
    if (query.isBlank()) return
    viewModelScope.launch {
      _isThinking.value = true
      _thinkingResult.value = null

      val res = repository.deepReasoningTask(
        query = query,
        targetLanguage = _selectedLanguage.value,
        taskType = "grammar_deep_dive"
      )

      _thinkingResult.value = res.getOrElse { "Alpha. Error en análisis profundo: ${it.localizedMessage}" }
      _isThinking.value = false
    }
  }

  fun runFastLookup(word: String) {
    if (word.isBlank()) return
    viewModelScope.launch {
      val res = repository.fastVocabularyLookup(word, _selectedLanguage.value)
      _fastLookupResult.value = res.getOrElse { "Alpha. No se pudo obtener traducción rápida." }
    }
  }

  fun analyzeThreat(description: String, onFinished: () -> Unit = {}) {
    if (description.isBlank()) return
    viewModelScope.launch {
      _isAnalyzingThreat.value = true
      val res = repository.analyzeRiskOrThreat(description)
      val diagnosis = res.getOrElse { "Alpha. Diagnóstico interrumpido por red." }
      _threatAnalysisResult.value = diagnosis

      // Automatically register into private threat records
      database.threatRecordDao().insert(
        ThreatRecord(
          subject = description.take(40) + if (description.length > 40) "..." else "",
          category = "Entorno / Riesgo Privado",
          severity = if (diagnosis.contains("Crítico", true)) "Crítica" else if (diagnosis.contains("Alto", true)) "Alta" else "Moderada",
          details = description,
          recommendation = diagnosis
        )
      )

      _isAnalyzingThreat.value = false
      onFinished()
    }
  }

  fun addProtectedPerson(name: String, relationship: String, priority: String, notes: String) {
    viewModelScope.launch {
      database.protectedPersonDao().insert(
        ProtectedPerson(
          name = name,
          relationship = relationship,
          priority = priority,
          notes = notes
        )
      )
    }
  }

  fun deleteProtectedPerson(person: ProtectedPerson) {
    viewModelScope.launch {
      database.protectedPersonDao().delete(person)
    }
  }

  fun deleteThreat(threat: ThreatRecord) {
    viewModelScope.launch {
      database.threatRecordDao().delete(threat)
    }
  }

  fun addCustomRule(ruleText: String) {
    viewModelScope.launch {
      val count = database.customRuleDao().getCount()
      val ruleNumber = 10 + count
      database.customRuleDao().insert(
        CustomRule(
          ruleNumber = ruleNumber,
          ruleText = ruleText
        )
      )
      // Notify in chat
      sendMessage("He incorporado al reglamento: Regla $ruleNumber: $ruleText. Por favor confírmame que está asimilada.")
    }
  }

  fun deleteCustomRule(rule: CustomRule) {
    viewModelScope.launch {
      database.customRuleDao().delete(rule)
    }
  }

  fun addVocabularyItem(word: String, phonetic: String, translation: String, example: String) {
    viewModelScope.launch {
      database.vocabularyDao().insert(
        VocabularyItem(
          word = word,
          phonetic = phonetic,
          translation = translation,
          language = _selectedLanguage.value,
          exampleSentence = example
        )
      )
    }
  }

  fun deleteVocabularyItem(item: VocabularyItem) {
    viewModelScope.launch {
      database.vocabularyDao().delete(item)
    }
  }

  fun createCheckpoint(title: String, summary: String) {
    viewModelScope.launch {
      database.checkpointDao().insert(
        PracticeCheckpoint(
          title = title,
          summary = summary,
          language = _selectedLanguage.value
        )
      )
    }
  }

  fun clearChat() {
    viewModelScope.launch {
      database.conversationDao().clearByLanguage(_selectedLanguage.value)
    }
  }

  override fun onCleared() {
    super.onCleared()
    ttsManager.shutdown()
    speechHelper.stopListening()
  }
}
