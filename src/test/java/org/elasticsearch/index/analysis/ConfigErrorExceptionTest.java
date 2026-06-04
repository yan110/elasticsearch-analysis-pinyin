package org.elasticsearch.index.analysis;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigErrorExceptionTest {

    @Test
    public void testMessage() {
        ConfigErrorException ex = new ConfigErrorException("test error");
        assertEquals("test error", ex.getMessage());
    }

    @Test
    public void testIsRuntimeException() {
        ConfigErrorException ex = new ConfigErrorException("err");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void testEmptyMessage() {
        ConfigErrorException ex = new ConfigErrorException("");
        assertEquals("", ex.getMessage());
    }

    @Test
    public void testNullMessage() {
        ConfigErrorException ex = new ConfigErrorException(null);
        assertNull(ex.getMessage());
    }
}
