package fr.alessdevita.devlibfx.sbc.bridge.model;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CommandSpec {

    private final List<String> command;
    private final Path workingDir;
    private final Map<String, String> env;
    private final Duration timeout;

    public CommandSpec(List<String> command) {
        this(command, null, Map.of(), null);
    }

    public CommandSpec(List<String> command, Path workingDir, Map<String, String> env, Duration timeout) {
        this.command = List.copyOf(Objects.requireNonNull(command, "command"));
        this.workingDir = workingDir;
        this.env = env == null ? Map.of() : Map.copyOf(env);
        this.timeout = timeout;
    }

    public List<String> getCommand() {
        return command;
    }

    public Path getWorkingDir() {
        return workingDir;
    }

    public Map<String, String> getEnv() {
        return env;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public static Builder builder(String... cmd) {
        return new Builder(cmd);
    }

    public static class Builder {
        private final List<String> command = new ArrayList<>();
        private Path workingDir;
        private Map<String, String> env = Map.of();
        private Duration timeout;

        public Builder(String... cmd) {
            for (String c : cmd) command.add(c);
        }

        public Builder workingDir(Path workingDir) {
            this.workingDir = workingDir;
            return this;
        }

        public Builder env(Map<String, String> env) {
            this.env = env;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public CommandSpec build() {
            return new CommandSpec(command, workingDir, env, timeout);
        }
    }
}

