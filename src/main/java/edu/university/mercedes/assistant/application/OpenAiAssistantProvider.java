package edu.university.mercedes.assistant.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiAssistantProvider implements AssistantProvider {
    private final MercedesGuideAssistant offlineGuide = new MercedesGuideAssistant();
    private final ObjectMapper mapper;
    private final RestClient client;
    private final String key;
    private final String model;
    public OpenAiAssistantProvider(ObjectMapper mapper, @Value("${app.ai.api-key:}") String key,
                                  @Value("${app.ai.model:gpt-4.1-mini}") String model) {
        this.mapper = mapper; this.key = key; this.model = model;
        this.client = RestClient.builder().baseUrl("https://api.openai.com/v1").build();
    }
    @Override public String reply(List<Turn> conversation) {
        if (key.isBlank()) return offlineGuide.reply(conversation);
        var input = conversation.stream().map(t -> Map.of("role", t.role(), "content", t.content())).toList();
        var body = Map.of("model", model, "instructions",
                "Help with Mercedes-Benz models and this university marketplace. Compare models accurately, ask about preferences when useful, and do not invent specifications or live prices. Reply in the user's language.",
                "input", input, "max_output_tokens", 350);
        try {
            String raw = client.post().uri("/responses").header(HttpHeaders.AUTHORIZATION, "Bearer " + key)
                    .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class);
            JsonNode root = mapper.readTree(raw);
            StringBuilder answer = new StringBuilder();
            for (JsonNode item : root.path("output")) for (JsonNode content : item.path("content"))
                if ("output_text".equals(content.path("type").asText())) answer.append(content.path("text").asText());
            if (answer.isEmpty()) throw new IllegalStateException("The assistant returned no response.");
            return answer.toString();
        } catch (RestClientException ex) { throw new IllegalStateException("The assistant service is unavailable.", ex); }
    }
}
