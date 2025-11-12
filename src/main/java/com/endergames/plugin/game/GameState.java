package com.endergames.plugin.game;

public enum GameState {
    WAITING("Waiting"),
    STARTING("Starting"),
    GRACE_PERIOD("Grace Period"),
    ACTIVE("Active"),
    ENDING("Ending"),
    DISABLED("Disabled");

    private final String displayName;

    GameState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
