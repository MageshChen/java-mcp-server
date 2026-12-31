# Java MCP server (stdio)

Needs JDK 17+ and Maven.

## Build
    mvn clean package

## Test
    npx @modelcontextprotocol/inspector java -jar target/java-mcp-server.jar

## Claude Desktop
Settings > Desktop app > Manage (next to Extensions) > Local MCP servers > Edit config.
Add this inside the outer braces, then quit and reopen Claude:

    "mcpServers": {
      "java-mcp-server": {
        "command": "java",
        "args": ["-jar", "/full/path/to/target/java-mcp-server.jar"]
      }
    }

On Windows, double each backslash in the path.

## Claude Code
    claude mcp add java-mcp-server -- java -jar /full/path/to/target/java-mcp-server.jar

## Add your own tool
Copy wordCount() in Server.java, change it, and list it in .tools(...).
Never print to System.out: it breaks the protocol.
