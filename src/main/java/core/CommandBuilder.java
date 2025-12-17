package core;

import db.BackupStrategy;

import java.util.ArrayList;
import java.util.List;

public class CommandBuilder {

    private final BackupStrategy strategy;

    public CommandBuilder(BackupStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Builds the final command list that will be passed to ProcessBuilder.
     * This method is intentionally dumb: no env vars, no execution, no IO.
     */
    public List<String> build() {
        List<String> command = new ArrayList<>(strategy.buildCommand());

        if (command.isEmpty()) {
            throw new IllegalStateException("Generated command is empty");
        }

        return command;
    }

    /**
     * Utility method for logging / dry-run output.
     * NEVER include secrets here.
     */
    public String asString() {
        return String.join(" ", build());
    }
}
