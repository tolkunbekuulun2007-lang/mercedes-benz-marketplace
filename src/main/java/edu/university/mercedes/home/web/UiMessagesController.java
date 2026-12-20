package edu.university.mercedes.home.web;

import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.ResourceBundle;

@RestController
public class UiMessagesController {
    private final MessageSource messages;
    public UiMessagesController(MessageSource messages) { this.messages = messages; }

    @GetMapping("/api/v1/ui-messages")
    public java.util.Map<String, String> messages(@RequestParam(defaultValue = "en") String lang) {
        Locale locale = switch (lang) { case "ru" -> Locale.forLanguageTag("ru"); case "ky" -> Locale.forLanguageTag("ky"); default -> Locale.ENGLISH; };
        var result = new LinkedHashMap<String, String>();
        ResourceBundle.getBundle("messages", Locale.ROOT).keySet().stream().sorted()
                .forEach(key -> result.put(key, messages.getMessage(key, null, locale)));
        return result;
    }
}
