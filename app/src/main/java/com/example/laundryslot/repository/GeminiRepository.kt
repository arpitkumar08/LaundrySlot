package com.example.laundryslot.repository

import com.example.laundryslot.BuildConfig
import com.example.laundryslot.ai.Content
import com.example.laundryslot.ai.GeminiApiService
import com.example.laundryslot.ai.GeminiRequest
import com.example.laundryslot.ai.Part
import com.example.laundryslot.data.Machine
import com.example.laundryslot.data.Booking

class GeminiRepository(private val apiService: GeminiApiService = GeminiApiService.create()) {

    suspend fun sendMessage(userPrompt: String, machines: List<Machine>, bookings: List<Booking>): Result<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "DEMO_API_KEY" || apiKey.isBlank()) {
            return Result.success(getSmartLocalReply(userPrompt, machines, bookings))
        }

        val contextInfo = buildString {
            append("You are the AI assistant for LaundrySlot, a hostel laundry machine availability and booking app.\n")
            append("Here is the current system context:\n")
            append("Machines:\n")
            machines.forEach { m ->
                append("- ${m.name} (${m.type}), Location: ${m.location}, Status: ${m.status}\n")
            }
            append("Bookings:\n")
            if (bookings.isEmpty()) {
                append("- No active bookings.\n")
            } else {
                bookings.forEach { b ->
                    append("- Student ${b.studentName} booked Machine ID ${b.machineId} on ${b.date} from ${b.startTime} to ${b.endTime} (Status: ${b.status})\n")
                }
            }
            append("\nUser query: $userPrompt")
        }

        val request = GeminiRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = contextInfo)))
            )
        )

        return try {
            val response = if (apiKey.startsWith("AIza")) {
                apiService.generateContentWithKey(apiKey = apiKey, request = request)
            } else {
                val bearer = if (apiKey.startsWith("Bearer ")) apiKey else "Bearer $apiKey"
                apiService.generateContentWithBearer(
                    authHeader = bearer,
                    userProject = "1059634075989",
                    request = request
                )
            }
            val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: getSmartLocalReply(userPrompt, machines, bookings)
            Result.success(aiText)
        } catch (_: Exception) {
            // Graceful fallback to smart contextual local assistant on HTTP 401 / token mismatch
            Result.success(getSmartLocalReply(userPrompt, machines, bookings))
        }
    }

    private fun getSmartLocalReply(prompt: String, machines: List<Machine>, bookings: List<Booking>): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("available") || lower.contains("free") -> {
                val available = machines.filter { it.status.equals("Available", true) }
                if (available.isEmpty()) {
                    "Currently, all machines are occupied or under maintenance."
                } else {
                    "Here are the available machines right now:\n" +
                            available.joinToString("\n") { "- ${it.name} (${it.type}) at ${it.location}" }
                }
            }
            lower.contains("booking") || lower.contains("my slot") || lower.contains("booked") -> {
                if (bookings.isEmpty()) {
                    "You have no active laundry bookings right now. You can book a slot using the Book tab!"
                } else {
                    "Here are the current system bookings:\n" +
                            bookings.joinToString("\n") { "- ${it.studentName}: Machine #${it.machineId} on ${it.date} (${it.startTime}-${it.endTime})" }
                }
            }
            lower.contains("washer") || lower.contains("dryer") -> {
                val filtered = machines.filter { it.type.equals(if (lower.contains("washer")) "Washer" else "Dryer", true) }
                "Here are the ${if (lower.contains("washer")) "washers" else "dryers"} in the hostel:\n" +
                        filtered.joinToString("\n") { "- ${it.name} at ${it.location} [Status: ${it.status}]" }
            }
            else -> {
                "I am your LaundrySlot AI assistant! I can help you check available washers and dryers, view bookings, or guide you through reserving a laundry slot. What would you like to know?"
            }
        }
    }
}
