package com.example.demo.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.spec.ClientMcpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.google.cloud.vertexai.VertexAI;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class ChatClientConfig {

    @Value("${spring.ai.vertex.ai.project-id}")
    private String projectId;

    @Value("${spring.ai.vertex.ai.location}")
    private String location;

    @Value("${nasa.mcp.url:http://localhost:8000}")
    private String nasaMcpUrl;

    @Bean
    public VertexAI vertexAi() {
        return new VertexAI(projectId, location);
    }

    @Bean
    public ChatModel chatModel(VertexAI vertexAi) {
        return VertexAiGeminiChatModel.builder()
                .vertexAI(vertexAi)
                .defaultOptions(VertexAiGeminiChatOptions.builder()
                        .model(VertexAiGeminiChatModel.ChatModel.GEMINI_2_0_FLASH)
                        .temperature(0.4)
                        .build())
                .build();
    }

    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    @Bean
    public ObjectMapper mapper() {
        var om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.configure(JsonParser.Feature.INCLUDE_SOURCE_IN_LOCATION, true);
        return om;
    }

    @Bean
    public ToolCallbackProvider toolCallbackProvider(McpSyncClient... clients) throws Exception {
        return new SyncMcpToolCallbackProvider(clients);
    }

    @Bean
    public McpSyncClient nasaSseMcpClient(ObjectMapper mapper) {
         return createHttpMcpClient(mapper, nasaMcpUrl);
    }

//    @Bean
    public McpSyncClient nasaStdioMcpClient() {
        return createStdioMcpClient();
    }

    private McpSyncClient createHttpMcpClient(ObjectMapper mapper, String nasaMcpUrl) {
        HttpClient.Builder httpClient = HttpClient.newBuilder();
        ClientMcpTransport clientMcpTransport = new HttpClientSseClientTransport(httpClient, nasaMcpUrl, mapper);
        return McpClient.sync(clientMcpTransport)
                .requestTimeout(Duration.ofSeconds(60))
                .build();
    }

    private McpSyncClient createStdioMcpClient() {
        //use local built MCP server
        ServerParameters serverParameters = ServerParameters.builder("node")
                .args("/Users/mike/hackathon2025/demo/NASA-MCP-server/dist/index.js")
                .build();

        ClientMcpTransport clientMcpTransport = new StdioClientTransport(serverParameters);
        McpSchema.Implementation implementation = new McpSchema.Implementation("nasa-mcp-client", "1.0.0");
        return McpClient.sync(clientMcpTransport)
                .clientInfo(implementation)
                .requestTimeout(Duration.ofSeconds(60))
                .build();
    }

}
