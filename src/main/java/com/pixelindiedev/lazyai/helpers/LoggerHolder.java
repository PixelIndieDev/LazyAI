package com.pixelindiedev.lazyai.helpers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggerHolder {
    public static final Logger modLogger = LoggerFactory.getLogger("LazyAI");

    private LoggerHolder() {
        // prevent being initialized (error on "new ...")
    }
}
