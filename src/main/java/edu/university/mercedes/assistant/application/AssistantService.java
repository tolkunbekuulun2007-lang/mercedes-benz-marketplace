package edu.university.mercedes.assistant.application;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class AssistantService {
    private final AssistantProvider provider;
    public AssistantService(AssistantProvider provider) { this.provider = provider; }
    public String reply(List<AssistantProvider.Turn> history, String message) {
        return reply(history, message, null);
    }
    public String reply(List<AssistantProvider.Turn> history, String message, String pageContext) {
        var conversation = new ArrayList<AssistantProvider.Turn>();
        if (history != null) conversation.addAll(history);
        String context = pageContext == null || pageContext.isBlank() ? "" : "Current page context: " + pageContext.trim() + "\n\n";
        conversation.add(new AssistantProvider.Turn("user", context + message.trim()));
        return provider.reply(List.copyOf(conversation));
    }
}
