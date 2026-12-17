# Sentry error reporting

This integration reports pack conversion failures. Configure ORAXEN_BEDROCK_SENTRY_DSN from the matching MineGeo project. Leave the variable unset to disable reporting. Keep credentials and DSNs out of version control.

Reports retain exception types and stack frames. Exception messages are removed to protect player data. Tracing and log forwarding are off.

The Java test in tests/SentrySmoke.java exercises the reporter when SENTRY_ENVIRONMENT=test. Use a test DSN.
