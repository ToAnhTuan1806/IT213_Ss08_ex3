package com.example.ex3.config;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

/**
 * Mo hinh Chat LLM cuc bo dong vai tro phat sinh phan hoi tu context
 */
public class LocalFallbackChatModel implements ChatModel {

    @Override
    public ChatResponse call(Prompt prompt) {
        String userMessage = prompt.getContents();
        String responseContent = "Dua tren tai lieu quy che CRM duoc cung cap: " + userMessage;
        Generation generation = new Generation(new AssistantMessage(responseContent));
        return new ChatResponse(List.of(generation));
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return null;
    }
}
