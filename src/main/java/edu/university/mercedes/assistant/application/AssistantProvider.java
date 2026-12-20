package edu.university.mercedes.assistant.application;

import java.util.List;

public interface AssistantProvider {
    record Turn(String role, String content) { }
    String reply(List<Turn> conversation);
}
