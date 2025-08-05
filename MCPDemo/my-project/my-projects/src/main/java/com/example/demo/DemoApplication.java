package com.example.demo;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.shell.command.annotation.CommandScan;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@CommandScan
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

//    @Bean
    public CommandLineRunner commandLineRunner(ChatModel chatModel, List<McpSyncClient> clients) {
        return args -> {
            McpSyncClient mcpClient = clients.get(0);
            System.out.println(mcpClient.listTools().tools());

            var mcpResponse = mcpClient.callTool(new McpSchema.CallToolRequest("nasa/neo",
                    Map.of("start_date", "2025-07-28", "end_date", "2025-07-31")));

            System.out.println(mcpResponse);
            // Hardcoded user input - change this to a space-related query to better leverage NASA data
            String userInput = "Tell me about the Near Earth Objects(NEOs) that NASA is tracking," +
                    "can you give the largest Object?";

            // Create a system prompt that includes NASA data from the MCP server
            String systemPromptTemplate = """
                You are a helpful AI assistant that provides informative and concise responses.
                You have access to NASA data about near earth objects provided in this prompt.

                NASA Data: %s

                Use this NASA data to enhance your response when relevant, but don't mention that you're using this data unless asked.
                If no NASA data is available, provide the best response you can based on your training.
                """.formatted(mcpResponse.content().get(0));

            Message systemMessage = new SystemPromptTemplate(systemPromptTemplate).createMessage();

            // Create a user message with the input
            Message userMessage = new UserMessage(userInput);

            // Create a prompt with both messages
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

            // Send the prompt to Gemini and get the response
            System.out.println("Sending request to Gemini with NASA MCP data...");
            System.out.println("User: " + userInput);

            ChatClient client = ChatClient.builder(chatModel)
                    .build();

            var response = client.prompt(prompt).call();

            // Display the response
            System.out.println("Gemini: " + response.content());
            System.exit(0);
        };
    }
}