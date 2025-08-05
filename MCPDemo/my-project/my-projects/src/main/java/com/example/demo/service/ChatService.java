package com.example.demo.service;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.Getter;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    ChatModel chatModel;

    @Autowired
    ChatMemory chatMemory;

    @Autowired
    List<McpSyncClient> clients;

    record TimeWindow(String start, String end) {};

    public void newChatSession(String startDate, String endDate) {
        McpSyncClient mcpClient = clients.getFirst();

        String actualStartDate = startDate;
        String actualEndDate = endDate;

        if (startDate == null || endDate == null) {
            var window = getDefaultTimeWindow();
            actualStartDate = window.start;
            actualEndDate = window.end;
        }

        var mcpResponse = mcpClient.callTool(new McpSchema.CallToolRequest("nasa/neo",
                Map.of("start_date", actualStartDate, "end_date", actualEndDate)));

        String systemPrompt = """
            You are a helpful AI assistant that provides informative and concise responses.
            You have access to NASA data about near earth objects provided in this prompt.

            NASA Data: %s

            Use this NASA data to enhance your response when relevant, but don't mention that you're using this data unless asked.
            If no NASA data is available, provide the best response you can based on your training.
            response concisely, and with a dark morbid snarky sense of humor.
            """.formatted(mcpResponse.content().getFirst());

        chatMemory.clear("0");
        chatMemory.add("0",  new SystemPromptTemplate(systemPrompt).createMessage());
    }


    public String prompt(String userInput) {
        if (chatMemory.get("0", 1).isEmpty()) {
            var window = getDefaultTimeWindow();
            newChatSession(window.start, window.end);
        }

        ChatClient client = ChatClient.builder(chatModel)
                .build();

        var userMessage = new UserMessage(userInput);
        chatMemory.add("0", userMessage);
        Prompt prompt = new Prompt(chatMemory.get("0", 20));

        var chatResponse = client.prompt(prompt)
                .call();
        chatMemory.add("0", new AssistantMessage(chatResponse.content()));
        return chatResponse.content();
    }

    private TimeWindow getDefaultTimeWindow() {
        return new TimeWindow("2025-07-28", "2025-07-31"); // this is good one that actually works
//        return new TimeWindow(LocalDateTime.now().minusDays(7).format(formatter),  LocalDateTime.now().format(formatter));
    }
}
