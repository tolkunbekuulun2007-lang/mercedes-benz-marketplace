package edu.university.mercedes.assistant.web;
import edu.university.mercedes.assistant.application.AssistantProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record AssistantRequest(@NotBlank @Size(max=1200) String message, @Size(max=10) List<@Valid Turn> history, @Size(max=300) String pageContext) {
    public AssistantRequest(String message, List<Turn> history) { this(message, history, null); }
    public record Turn(@Pattern(regexp="user|assistant") String role, @NotBlank @Size(max=2000) String content) { }
    public List<AssistantProvider.Turn> turns() {
        return history == null ? List.of() : history.stream().map(t -> new AssistantProvider.Turn(t.role(), t.content())).toList();
    }
}
