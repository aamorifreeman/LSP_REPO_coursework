# Howard University Event Registration System

CSCI 363 Semester Capstone, Option 2

Aamori Freeman

This Java 17 project manages campus events, attendee records, and event registrations. The JUnit 5 suite exercises the application directly through `EventRegistrationService`.

## Compile and run

Use JDK 17 or later and [JUnit Platform Console Standalone 1.11.4](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar). Set `JUNIT_JAR` to the absolute path of that JAR. Run the commands below from the course repository root or from the directory where you extracted `LSP_Project.zip`. Leave the JAR outside the ZIP.

```sh
JUNIT_JAR="/absolute/path/to/junit-platform-console-standalone-1.11.4.jar"
BUILD_DIR="$(mktemp -d)"

find src/org/howard/edu/lsp/project test/org/howard/edu/lsp/project \
  -name '*.java' -print0 |
  xargs -0 javac --release 17 -classpath "$JUNIT_JAR" -d "$BUILD_DIR"

java -jar "$JUNIT_JAR" execute --class-path "$BUILD_DIR" \
  --select-package org.howard.edu.lsp.project --fail-if-no-tests
```

## Design

- `Event`, `Attendee`, and `Registration` are immutable records. The event and attendee identifiers are supplied by the caller. The service assigns a UUID and timestamp to each registration.
- `EventRegistrationService` holds records in memory and coordinates domain rules. Registration and event changes are synchronized within a service instance so that competing requests cannot claim the same final seat.
- The caller supplies an organizer role for event management. A deployed HTTP adapter would derive that role from an authenticated account.
- An attendee has one registration record per event, including canceled registrations. A canceled registration frees a seat, and canceling an event cancels its active registrations. Both roster queries return active registrations.
- `RegistrationException` reports domain validation failures. The injected clock makes event date and timestamp tests repeatable.

`CloudArchitecture.pdf` describes a proposed GCP deployment. The classroom implementation keeps data in memory for the lifetime of the service instance.
