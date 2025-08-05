package com.example.demo.shell;

import com.example.demo.service.ChatService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.command.CommandRegistration;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;
import org.springframework.shell.standard.ShellComponent;

@ShellComponent
@Command
public class ShellCommands {

    private static final String TEST = """
                Tell me about the Near Earth Objects(NEOs) that NASA is tracking,
                can you give me the largest Object?
    """;

    private static final String ANALYZE_NEOS = """
            
            """;

    @Autowired
    ChatService chatService;

    @Autowired
    ChatMemory chatMemory;

    @Command(command = "new-session", description = "starts a new session with the LLM")
    public void newSession(
            @Option(longNames = {"start-date", "start"}, shortNames = {'s'},
                    arity = CommandRegistration.OptionArity.EXACTLY_ONE) String startDate,
            @Option(longNames = {"end-date", "end"}, shortNames = {'e'},
                    arity = CommandRegistration.OptionArity.EXACTLY_ONE) String endDate
    ) {
        chatService.newChatSession(startDate, endDate);
        System.out.println("success");
    }

    @Command(command = "show-system-prompt")
    public void showSystemPrompt() {
        System.out.println(chatMemory.get("0", 1).getFirst().getText());
    }

    @Command(command = "prompt", description = "sends a prompt to the LLM")
    public void prompt(String prompt) {
        System.out.println(chatService.prompt(prompt));
    }

    @Command(command = "analyze", description = "prompt to analyze neos attributes")
    public void analyzeNeos() {
        System.out.println(chatService.prompt(ANALYZE_NEOS));
    }

    @Command(command = "test")
    public void testNeos() {
        System.out.println(chatService.prompt(TEST));
    }

    @Command(command = "chat-history")
    public void chatHistory() {
        chatMemory.get("0", 10).forEach(System.out::println);
    }
}
