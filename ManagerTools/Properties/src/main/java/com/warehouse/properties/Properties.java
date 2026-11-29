package com.warehouse.properties;

import javax.naming.InitialContext;
import javax.naming.NamingException;

public class Properties {

    private static final String JNDI_TEMPLATE = "jndi";

    protected String getStringPropertyValue(String jndi, String value) {
        return JNDI_TEMPLATE.equals(value) ? ((String) lookup(jndi)).trim() : value;
    }

    protected String getIntegerPropertyValue(String jndi, String value) {
        return JNDI_TEMPLATE.equals(value) ? String.valueOf((Integer) lookup(jndi)) : value;
    }

    protected String getBooleanPropertyValue(String jndi, String value) {
        return JNDI_TEMPLATE.equals(value) ? String.valueOf((Boolean) lookup(jndi)) : value;
    }

    private static <T> T lookup(final String jndi) {
        try {
            return InitialContext.doLookup(jndi);
        } catch (final NamingException e) {
            throw new IllegalStateException("JNDI lookup failed for " + jndi, e);
        }
    }
}
