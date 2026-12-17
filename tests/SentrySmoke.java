package dev.oraxenbedrock;

public class SentrySmoke {
    public static void main(String[] args) {
        if (!"test".equals(System.getenv("SENTRY_ENVIRONMENT"))) throw new IllegalStateException();
        FailureReporter.report(new IllegalStateException("private-player-token"));
        FailureReporter.close();
    }
}
