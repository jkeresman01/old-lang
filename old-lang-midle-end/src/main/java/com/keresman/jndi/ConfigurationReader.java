package com.keresman.jndi;

import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Hashtable;
import java.util.Properties;

public final class ConfigurationReader {

    private static final Path DEFAULT_DIRECTORY = Path.of("conf");
    private static final String FILE_NAME = "app.conf";

    private final Properties properties;

    private ConfigurationReader(Properties properties) {
        this.properties = properties;
    }

    public static ConfigurationReader load() {
        return load(DEFAULT_DIRECTORY);
    }

    private static ConfigurationReader load(Path directory) {
        Hashtable<String, String> environment = new Hashtable<>();
        environment.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.fscontext.RefFSContextFactory");
        environment.put(Context.PROVIDER_URL, "file:%s".formatted(directory.toAbsolutePath()));

        try(InitialDirContextClosable context = new InitialDirContextClosable(environment)) {
            Object configurationFile = context.lookup(FILE_NAME);
            Properties properties = new Properties();

            try(Reader reader = Files.newBufferedReader(Path.of(configurationFile.toString()))) {
                properties.load(reader);
            }

            return new ConfigurationReader(properties);
        } catch (NameNotFoundException e) {
            throw new IllegalStateException("No can do, file doesn't exists: %s"
                    .formatted(directory.toAbsolutePath().resolve(FILE_NAME)), e);
        } catch (NamingException | IOException e) {
        throw new IllegalStateException("Failed to load this super important configuration shit: %s, %s"
                .formatted(directory.resolve(FILE_NAME), e.getMessage()), e);
        }
    }

    public String getString(ConfigurationKey key) {
        String value = properties.getProperty(key.name());
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("No configuration key found: %s".formatted(key.name()));
        }

        return value.stripTrailing();
    }

    public int getInt(ConfigurationKey key) {
        String value = getString(key);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("This shit needs to be a number %s".formatted(value), e);
        }
    }
}
