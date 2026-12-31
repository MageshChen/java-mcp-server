package com.example.mcp;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import io.modelcontextprotocol.spec.McpSchema.Tool;

public class Server {

    public static void main(String[] args) {
        McpServer.sync(new StdioServerTransportProvider(McpJsonDefaults.getMapper()))
                .serverInfo("java-mcp-server", "1.0.0")
                .capabilities(ServerCapabilities.builder().tools(false).build())
                .tools(currentTime(), add(), wordCount())
                .build();
    }

    static SyncToolSpecification currentTime() {
        return tool("current_time", "Returns the current date and time of this computer",
                schema(Map.of(), List.of()),
                in -> ZonedDateTime.now().toString());
    }

    static SyncToolSpecification add() {
        Map<String, Object> number = Map.of("type", "number");
        return tool("add", "Adds two numbers",
                schema(Map.of("a", number, "b", number), List.of("a", "b")),
                in -> String.valueOf(((Number) in.get("a")).doubleValue()
                        + ((Number) in.get("b")).doubleValue()));
    }

    static SyncToolSpecification wordCount() {
        return tool("word_count", "Counts the words in a piece of text",
                schema(Map.of("text", Map.of("type", "string")), List.of("text")),
                in -> {
                    String text = ((String) in.get("text")).strip();
                    return String.valueOf(text.isEmpty() ? 0 : text.split("\\s+").length);
                });
    }

    private static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        return Map.of("type", "object", "properties", properties, "required", required);
    }

    private static SyncToolSpecification tool(String name, String description,
            Map<String, Object> inputSchema, Function<Map<String, Object>, String> action) {
        return SyncToolSpecification.builder()
                .tool(Tool.builder(name, inputSchema).description(description).build())
                .callHandler((exchange, request) -> CallToolResult.builder()
                        .addTextContent(action.apply(request.arguments()))
                        .build())
                .build();
    }
}
