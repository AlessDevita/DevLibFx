package fr.alessdevita.devlibfx.ai.tools;

import java.util.Objects;

public class ToolResult {

    private final boolean ok;
    private final String content;

    private ToolResult(boolean ok, String content) {
        this.ok = ok;
        this.content = Objects.requireNonNull(content, "content");
    }

    public static ToolResult ok(String content) {
        return new ToolResult(true, content);
    }

    public static ToolResult error(String content) {
        return new ToolResult(false, content);
    }

    public boolean isOk() {
        return ok;
    }

    public String getContent() {
        return content;
    }
}

