# NASA MCP Integration with Spring AI and Spring Shell

This project demonstrates how to integrate the NASA Mission Control Protocol (MCP) server with a Spring Boot application using Spring AI's MCP Client Boot Starter and Spring Shell to create an interactive chat experience enhanced with NASA data.

## Prerequisites

- Java 24
- Gradle
- NASA MCP Server (running locally or remotely)
- Google Cloud account with Vertex AI API enabled (for the Gemini AI model)

## Dependencies

This project uses the following key dependencies:
- `spring-ai-vertex-ai-gemini-spring-boot-starter`: For interacting with Google's Gemini AI model
- `spring-ai-mcp-client-spring-boot-starter`: For interacting with the NASA MCP server
- `spring-shell-starter`: For providing an interactive command-line interface

## Setup

### 1. Configure Google Cloud Authentication

```bash
# Set your Google Cloud project
gcloud config set project <your_hackathon_project> 

# Login with application default credentials
gcloud auth application-default login <your_hackathon_email>
```

### 2. Run the NASA MCP Server

The NASA MCP server provides data that enhances the AI responses with NASA-specific information. To run the server:

```bash
# If using the npm package
npx -y supergateway --stdio "env NASA_API_KEY=$NASA_KEY npx -y @programcomputer/nasa-mcp-server@latest"
```

The MCP server will run on http://localhost:8000 by default.

### 3. Configure the Application (Optional)

The application is configured to connect to:
- Google Vertex AI in the us-central1 region
- NASA MCP server at http://localhost:8000

If you need to change these settings, update the `application.yml` file.

## Running the Application

To run the application:

```bash
./gradlew bootRun
```

This will start the Spring Shell application, providing an interactive command-line interface.

## Available Commands

Once the application is running, you can use the following shell commands:

- `new-session `: Starts a new chat session with NASA NEO data for the specified date range
- `prompt <your question>`: Sends a custom prompt to the AI
- `test`: Sends a predefined prompt about NASA Near Earth Objects
- `analyze`: Analyzes NEO attributes (predefined prompt)
- `show-system-prompt`: Shows the current system prompt with NASA data
- `chat-history`: Shows the conversation history

## How It Works

1. The application uses Spring AI's MCP Client to fetch NASA data about Near Earth Objects (NEOs) for a specified date range.
2. This NASA data is incorporated into a system prompt that instructs the AI model (Google's Gemini) to use the data when responding to space-related queries.
3. The Spring Shell interface allows users to interact with the AI through various commands.
4. Chat history is maintained in memory, allowing for conversational interactions.
5. The AI is configured to respond with informative, concise answers with "a dark morbid snarky sense of humor."

## Example Usage

```
# Start a new session with data from July 28-31, 2025
new-session --start-date 2025-07-28 --end-date 2025-07-31

# Ask about Near Earth Objects
prompt Tell me about the Near Earth Objects that NASA is tracking

# Use the predefined test prompt
test

# View your conversation history
chat-history
```

## Troubleshooting

- If you see connection errors to the NASA MCP server, ensure it's running at the configured URL (default: http://localhost:8000).
- For Google Cloud authentication issues, verify that:
  - You've completed the authentication steps with `gcloud auth application-default login`
  - The Vertex AI API is enabled in your Google Cloud project
  - Your project has the necessary permissions
- If the application seems to ignore your NASA MCP server, check the `nasa.mcp.url` property in your configuration.