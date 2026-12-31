package com.keresman.jndi;

/** 
* One additional santa cluase
*
*          /\
*         /  \
*        /____\
*       ( o  o )
*       /| ^ |\
*      / |___| \
*        /___\
*
**/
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
