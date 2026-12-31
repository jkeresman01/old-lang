package com.keresman.jndi;

import javax.naming.NamingException;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;

/** An initial naming context that may be closed with try-with-resources. */
public class InitialDirContextClosable extends InitialDirContext implements AutoCloseable {
    /**
     * Opens a naming context with the supplied JNDI environment.
     *
     * @param environment provider and context settings
     * @throws NamingException if the context cannot be initialized
     */
    public InitialDirContextClosable(Hashtable<?, ?> environment) throws NamingException {
        super(environment);
    }
}
