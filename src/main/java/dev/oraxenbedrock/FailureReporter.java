package dev.oraxenbedrock;

import io.sentry.SentryClient;
import io.sentry.SentryEvent;
import io.sentry.SentryOptions;

// A dedicated client avoids installing hooks in the shared Minecraft JVM.
final class FailureReporter {
    private static SentryClient client;

    static synchronized void report(Throwable failure) {
        try {
            String dsn = System.getenv("ORAXEN_BEDROCK_SENTRY_DSN");
            if (dsn == null || dsn.isBlank()) return;
            if (client == null) {
                SentryOptions options = new SentryOptions();
                options.setDsn(dsn);
                options.setEnvironment(System.getenv().getOrDefault("SENTRY_ENVIRONMENT", "production"));
                options.setAttachServerName(false);
                options.setSendDefaultPii(false);
                options.setBeforeSend((event, hint) -> {
                    if (event.getExceptions() == null) return null;
                    for (var error : event.getExceptions()) error.setValue(null);
                    event.setUser(null);
                    event.setThreads(null);
                    return event;
                });
                client = new SentryClient(options);
            }
            client.captureEvent(new SentryEvent(failure), null, null);
        } catch (RuntimeException | LinkageError unavailable) {
            // Monitoring must never mask the original exception.
        }
    }

    static synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
