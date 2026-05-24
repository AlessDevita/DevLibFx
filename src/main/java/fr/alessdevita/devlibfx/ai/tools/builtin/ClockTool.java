package fr.alessdevita.devlibfx.ai.tools.builtin;

import fr.alessdevita.devlibfx.ai.tools.Tool;
import fr.alessdevita.devlibfx.ai.tools.ToolResult;

import java.time.Instant;
import java.util.Map;

public class ClockTool implements Tool {
    @Override
    public String getName() {
        return "clock.now";
    }

    @Override
    public String getDescription() {
        return "Returns the current UTC time (ISO-8601). Args ignored.";
    }

    @Override
    public ToolResult execute(Map<String, Object> args) {
        return ToolResult.ok(Instant.now().toString());
    }
}

