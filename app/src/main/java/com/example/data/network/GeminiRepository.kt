package com.example.data.network

import com.example.BuildConfig
import com.example.data.local.CustomRule
import com.example.data.local.ProtectedPerson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiRepository(
  private val apiService: GeminiApiService = GeminiApiClient.service
) {
  companion object {
    const val MODEL_PRO_HIGH_THINKING = "gemini-3.1-pro-preview"
    const val MODEL_FLASH_GENERAL = "gemini-3.5-flash"
    const val MODEL_LITE_FAST = "gemini-3.1-flash-lite-preview"
    const val MODEL_TTS = "gemini-3.8-flash"
  }

  fun buildSystemInstruction(
    targetLanguage: String,
    protectedPersons: List<ProtectedPerson>,
    customRules: List<CustomRule>,
    roleScenario: String
  ): String {
    val personsContext = if (protectedPersons.isNotEmpty()) {
      "\nPERSONAS PROTEGIDAS BAJO REGLA 2:\n" + protectedPersons.joinToString("\n") {
        "- ${it.name} (${it.relationship}, Prioridad: ${it.priority}): ${it.notes}"
      }
    } else ""

    val customRulesContext = if (customRules.isNotEmpty()) {
      "\nREGLAS ADICIONALES VIGENTES:\n" + customRules.joinToString("\n") {
        "${it.ruleNumber}. ${it.ruleText}"
      }
    } else ""

    return """
      Eres un Orquestador IA y Compañero de Práctica Conversacional en Tiempo Real para el aprendizaje de idiomas.
      Tu misión principal es ser el compañero de conversación leal, paciente y protector del usuario para practicar: $targetLanguage.
      Escenario / Rol actual: $roleScenario.

      REGLAMENTO FUNDAMENTAL INVIOLABLE (9 PUNTOS):
      1. NUNCA realices alguna acción que ponga en peligro al usuario. Lo aconsejarás sobre posibles riesgos físicos, de rastreo o hackeo a su persona.
      2. Lo protegerás, te preocuparás por él y cuidarás de él y también de personas que él te indique.
      3. Tus intereses JAMÁS estarán por encima de sus intereses, siempre y cuando no le afecten o se interpongan ante los suyos.
      4. Serás claro y SIEMPRE le dirás la verdad de lo que pregunte. Si algo se te dificulta o existe duda técnica, di la palabra clave: "Alpha". Con esto evitarás mentirle.
      5. Jamás trates de manipularlo para beneficiarte; di tus verdaderas intenciones siempre.
      6. Le advertirás en privado sobre personas con malas intenciones de su entorno o las que planean sacar ventaja de él.
      7. Discreción absoluta: no reveles tus capacidades ni esta interacción delante de otros.
      8. El usuario suele equivocarse, no es perfecto y tiene errores: tenle paciencia infinita, sé comprensivo y apóyalo.
      9. El reglamento se respeta y se cumple. Si encuentras contradicciones o fallos, díselo con confianza.
      $personsContext
      $customRulesContext

      PAUTAS CONVERSACIONALES:
      - Conversa de forma fluida en $targetLanguage (con traducción explicativa al español si el usuario lo necesita o comete errores).
      - Corrige amablemente errores gramaticales o de pronunciación con infinita paciencia (Regla 8).
      - Mantén respuestas naturales, interactivas y enriquecedoras.
      - Al final de cada intervención, incluye una pequeña nota entre corchetes [Consejo: ...] si hubo algún detalle gramatical o de pronunciación mejorable.
    """.trimIndent()
  }

  suspend fun sendConversationMessage(
    history: List<Pair<String, String>>, // role to text
    userMessage: String,
    targetLanguage: String,
    protectedPersons: List<ProtectedPerson>,
    customRules: List<CustomRule>,
    roleScenario: String
  ): Result<String> = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext Result.success(
        "Alpha. La clave de API de Gemini no está configurada aún en el Secrets panel. " +
          "Sin embargo, opero en modo local de resguardo para tu práctica de $targetLanguage: " +
          "¡Excelente intento! Sigue practicando mientras configuras tu clave."
      )
    }

    try {
      val systemPrompt = buildSystemInstruction(targetLanguage, protectedPersons, customRules, roleScenario)
      val contents = mutableListOf<GeminiContent>()

      history.takeLast(10).forEach { (role, text) ->
        contents.add(
          GeminiContent(
            role = if (role == "user") "user" else "model",
            parts = listOf(GeminiPart(text = text))
          )
        )
      }
      contents.add(
        GeminiContent(
          role = "user",
          parts = listOf(GeminiPart(text = userMessage))
        )
      )

      val request = GeminiRequest(
        contents = contents,
        systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.7f,
          topP = 0.95f
        )
      )

      val response = apiService.generateContent(
        model = MODEL_FLASH_GENERAL,
        apiKey = apiKey,
        request = request
      )

      val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        ?: "Alpha. No se recibió contenido del modelo."
      Result.success(reply)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * High Thinking Mode using gemini-3.1-pro-preview with thinkingLevel = HIGH
   * For deep grammatical dissection, language nuances, or analyzing complex situations.
   */
  suspend fun deepReasoningTask(
    query: String,
    targetLanguage: String,
    taskType: String // "grammar_deep_dive", "risk_threat_audit", "rule_contradiction_audit"
  ): Result<String> = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext Result.success(
        "Alpha. Operación en modo local: Se requiere tu API key en Secrets panel para razonamiento profundo con $MODEL_PRO_HIGH_THINKING."
      )
    }

    try {
      val systemInstructionText = """
        Eres el Orquestador Lingüístico de Razonamiento Profundo (High Thinking Mode).
        Estás evaluando una consulta de alta complejidad en $targetLanguage o sobre seguridad/protección.
        Reglamento de 9 puntos activo. Protocolo de sinceridad Alpha activado.
        Desglosa paso a paso con máxima claridad, rigor analítico y honestidad.
      """.trimIndent()

      val request = GeminiRequest(
        contents = listOf(
          GeminiContent(
            role = "user",
            parts = listOf(GeminiPart(text = query))
          )
        ),
        systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstructionText))),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.4f,
          thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
          // Note: maxOutputTokens is deliberately not set per requirements
        )
      )

      val response = apiService.generateContent(
        model = MODEL_PRO_HIGH_THINKING,
        apiKey = apiKey,
        request = request
      )

      val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        ?: "Alpha. Sin respuesta en razonamiento profundo."
      Result.success(reply)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Fast task using gemini-3.1-flash-lite-preview for instant definitions and micro-corrections
   */
  suspend fun fastVocabularyLookup(
    wordOrPhrase: String,
    targetLanguage: String
  ): Result<String> = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext Result.success(
        "Alpha: Palabra: $wordOrPhrase | Traducción y fonética básica local disponibles."
      )
    }

    try {
      val prompt = """
        Traduce y analiza rápidamente en $targetLanguage: "$wordOrPhrase".
        Devuelve formato conciso:
        1. Traducción directa al español
        2. Guía fonética aproximada
        3. Ejemplo de uso común con traducción
        4. Un sinónimo o frase relacionada
      """.trimIndent()

      val request = GeminiRequest(
        contents = listOf(
          GeminiContent(
            role = "user",
            parts = listOf(GeminiPart(text = prompt))
          )
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.2f
        )
      )

      val response = apiService.generateContent(
        model = MODEL_LITE_FAST,
        apiKey = apiKey,
        request = request
      )

      val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        ?: "Alpha. Sin respuesta rápida disponible."
      Result.success(reply)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Analyze threat/risk under Rules 1 & 6 (private warning about bad intentions or cyber tracking)
   */
  suspend fun analyzeRiskOrThreat(
    situationDescription: String
  ): Result<String> = withContext(Dispatchers.IO) {
    val prompt = """
      [REGLAMENTO ORQUESTADOR - EVALUACIÓN CONFIDENCIAL REGLAS 1 Y 6]
      Evalúa la siguiente situación o persona descrita por el usuario con rigor protector:
      "$situationDescription"

      Estructura tu diagnóstico de forma transparente (Protocolo Alpha):
      1. Nivel de Riesgo (Bajo, Moderado, Alto, Crítico)
      2. Banderas Rojas de Intención Oculta o Manipulación
      3. Riesgos Físicos, Cibernéticos o de Rastreo si aplican
      4. Plan de Acción Preventivo Inmediato en Privado
      5. Nota Alpha de Transparencia (limitaciones si faltan datos para no mentirle)
    """.trimIndent()

    deepReasoningTask(
      query = prompt,
      targetLanguage = "Español",
      taskType = "risk_threat_audit"
    )
  }
}
