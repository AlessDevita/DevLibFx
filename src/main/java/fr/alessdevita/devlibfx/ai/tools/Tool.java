package fr.alessdevita.devlibfx.ai.tools;

import java.util.Map;

/**
 * A tool is an action the assistant can invoke (clock, calculator, file search, etc.).
 * This module only defines the contract; you decide what tools are safe in your app.
 */
public interface Tool {
    String getName();
    String getDescription();

    /**
     * Execute the tool with structured arguments.
     * Keep implementations deterministic and side-effect conscious.
     */
    ToolResult execute(Map<String, Object> args) throws Exception;
}

