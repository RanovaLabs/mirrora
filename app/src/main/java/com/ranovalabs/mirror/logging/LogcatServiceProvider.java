package com.ranovalabs.mirror.logging;

import android.util.Log;

import org.slf4j.ILoggerFactory;
import org.slf4j.IMarkerFactory;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.event.Level;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.helpers.LegacyAbstractLogger;
import org.slf4j.helpers.MessageFormatter;
import org.slf4j.helpers.NOPMDCAdapter;
import org.slf4j.spi.MDCAdapter;
import org.slf4j.spi.SLF4JServiceProvider;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Minimal SLF4J 2 binding that writes to logcat at INFO and above. It replaces logback-android,
 * whose XML configuration is resolved by reflection and doesn't survive R8 obfuscation.
 * Registered in META-INF/services/org.slf4j.spi.SLF4JServiceProvider.
 */
public final class LogcatServiceProvider implements SLF4JServiceProvider {

    private final ILoggerFactory loggerFactory = new Factory();
    private final IMarkerFactory markerFactory = new BasicMarkerFactory();
    private final MDCAdapter mdcAdapter = new NOPMDCAdapter();

    @Override
    public ILoggerFactory getLoggerFactory() {
        return loggerFactory;
    }

    @Override
    public IMarkerFactory getMarkerFactory() {
        return markerFactory;
    }

    @Override
    public MDCAdapter getMDCAdapter() {
        return mdcAdapter;
    }

    @Override
    public String getRequestedApiVersion() {
        return "2.0.99";
    }

    @Override
    public void initialize() {
    }

    private static final class Factory implements ILoggerFactory {
        private final ConcurrentMap<String, Logger> loggers = new ConcurrentHashMap<>();

        @Override
        public Logger getLogger(String name) {
            return loggers.computeIfAbsent(name, LogcatLogger::new);
        }
    }

    private static final class LogcatLogger extends LegacyAbstractLogger {
        private final String tag;

        LogcatLogger(String name) {
            this.name = name;
            // One tag for the whole app: in release builds logger names are obfuscated class names.
            this.tag = "Mirrora";
        }

        @Override
        public boolean isTraceEnabled() {
            return false;
        }

        @Override
        public boolean isDebugEnabled() {
            return false;
        }

        @Override
        public boolean isInfoEnabled() {
            return true;
        }

        @Override
        public boolean isWarnEnabled() {
            return true;
        }

        @Override
        public boolean isErrorEnabled() {
            return true;
        }

        @Override
        protected String getFullyQualifiedCallerName() {
            return null;
        }

        @Override
        protected void handleNormalizedLoggingCall(Level level, Marker marker, String pattern,
                                                   Object[] arguments, Throwable throwable) {
            String message = MessageFormatter.basicArrayFormat(pattern, arguments);
            int priority;
            switch (level) {
                case ERROR:
                    priority = Log.ERROR;
                    break;
                case WARN:
                    priority = Log.WARN;
                    break;
                case INFO:
                    priority = Log.INFO;
                    break;
                default:
                    return; // DEBUG/TRACE are disabled
            }
            if (throwable != null) {
                message = message + '\n' + Log.getStackTraceString(throwable);
            }
            Log.println(priority, tag, message);
        }
    }
}
