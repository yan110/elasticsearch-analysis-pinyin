package org.elasticsearch.index.analysis;

/**
 * Created by medcl on 16/8/22.
 */
public class ConfigErrorException extends RuntimeException {

    public ConfigErrorException(String message) {
        super(message);
    }
}
