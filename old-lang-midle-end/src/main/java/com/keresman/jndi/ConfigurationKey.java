package com.keresman.jndi;

public enum ConfigurationKey {
    MAX_OPTIMIZATION_ROUNDS("old.optimizer.max");

    private final String key;

    ConfigurationKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
