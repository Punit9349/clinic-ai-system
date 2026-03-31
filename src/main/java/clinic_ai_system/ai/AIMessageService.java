package clinic_ai_system.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class AIMessageService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final WebClient webClient = WebClient.create();

    public String generateMessage(String patientName, double score) {

        // 🔥 Clean & controlled prompt
        String prompt = """
        Generate a WhatsApp appointment reminder.

        Rules:
        - Only ONE message
        - Maximum 1-2 lines
        - No extra explanations
        - No multiple options
        - Use name: %s
        - If risk > 0.5, make it slightly urgent

        Return ONLY the final message.
        """.formatted(patientName);

        String url = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash-lite:generateContent?key=";

        // ✅ Correct request body
        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        try {
            Map response = webClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            System.out.println("✅ Gemini RAW: " + response);

            // 🔥 Safe parsing
            List candidates = (List) response.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                return fallbackMessage(patientName);
            }

            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");
            List parts = (List) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                return fallbackMessage(patientName);
            }

            String message = ((Map) parts.get(0)).get("text").toString();

            // 🔥 Clean output
            return message
                    .replace("\n", " ")
                    .replaceAll("\\s+", " ")
                    .trim();

        } catch (Exception e) {
            System.out.println("❌ Gemini ERROR: " + e.getMessage());
            return fallbackMessage(patientName);
        }
    }

    // 🔥 Fallback message (important for production)
    private String fallbackMessage(String patientName) {
        return "Hi " + patientName + ", this is a reminder for your appointment. Please confirm your availability.";
    }
}