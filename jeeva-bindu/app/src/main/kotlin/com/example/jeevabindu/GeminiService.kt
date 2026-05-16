package com.example.jeevabindu

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiService {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun findDonorsAI(query: String, donors: List<Donor>): String {
        return withContext(Dispatchers.IO) {
            val donorListText = donors.joinToString("\n") { 
                "${it.name}, Blood: ${it.bloodGroup}, Location: ${it.location}, Age: ${it.age}"
            }
            
            val prompt = """
                You are an AI assistant for a blood donor app called Jeeva-Bindu.
                Based on the following list of donors, answer the user request.
                
                Donors:
                $donorListText
                
                User Request: $query
                
                Return:
                - Matching donors (name, location)
                - A short message like "X donors available nearby"
                
                Keep response short and structured.
            """.trimIndent()

            try {
                val response = generativeModel.generateContent(content { text(prompt) })
                response.text ?: "No results found."
            } catch (e: Exception) {
                "Error connecting to AI: ${e.message}"
            }
        }
    }
}
