package com.keresman.jndi;

import javax.naming.Context;
import javax.naming.NamingException;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Hashtable;
import java.util.Properties;

import static com.keresman.utility.ExceptionUtils.callUnchecked;

/**
 * Loads optimizer settings from {@code conf/app.conf} through the filesystem
 * JNDI provider.
 */
public final class ConfigurationReader {

    private static final String COM_SUN_JNDI_FSCONTEXT_REF_FSCONTEXT_FACTORY = "com.sun.jndi.fscontext.RefFSContextFactory";

    private static final Path DEFAULT_DIRECTORY = Path.of("conf");
    private static final String FILE_NAME = "app.conf";

    private final Properties properties;

    private ConfigurationReader(Properties properties) {
        this.properties = properties;
    }

    /**
     * Loads the configuration from the default location.
     *
     * @return reader for the loaded properties
     * @throws RuntimeException if the filesystem context or configuration
     *                          cannot be read
     */
    public static ConfigurationReader getInstance() {
        return callUnchecked(ConfigurationReader::load, "Failed to load configuration");
    }

    private static ConfigurationReader load() throws IOException, NamingException {
        Hashtable<String, String> environment = new Hashtable<>();

        environment.put(Context.INITIAL_CONTEXT_FACTORY, COM_SUN_JNDI_FSCONTEXT_REF_FSCONTEXT_FACTORY);
        environment.put(Context.PROVIDER_URL, "file:%s".formatted(ConfigurationReader.DEFAULT_DIRECTORY.toAbsolutePath()));

        try(InitialDirContextClosable context = new InitialDirContextClosable(environment)) {
            Object configurationFile = context.lookup(FILE_NAME);
            Properties properties = new Properties();

            try(Reader reader = Files.newBufferedReader(Path.of(configurationFile.toString()))) {
                properties.load(reader);
            }

            return new ConfigurationReader(properties);
        }
    }

    /**
     * Returns the integer value for a key, or zero when it is not configured.
     *
     * @param key configuration key to read
     * @return configured integer value
     * @throws NumberFormatException if the property is not an integer
     */
    public int getValue(ConfigurationKey key) {
        String value = properties.getOrDefault(key.name(), "0").toString();
        return Integer.parseInt(value.stripTrailing());
    }
}
