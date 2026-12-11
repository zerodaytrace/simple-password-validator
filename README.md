# ValidatePassword

A simple console program written in Java that checks whether a user-entered password meets basic strength rules.

## Overview

The program prompts the user for a password and reports whether it is valid or invalid based on three conditions. If a password is invalid, the prompt repeats — up to **three attempts** (`MAX_ATTEMPTS`) — showing how many tries remain; after exhausting them, the program exits:

1. **Length** — A password must have at least **eight characters**.
2. **Character set** — A password may consist of only **letters and digits** (no spaces, symbols, etc.).
3. **Digits** — A password must contain at least **two digits**.

The program also reports an estimated password **strength** for valid passwords, using entropy in bits (pool size from character variety × effective length). Repeated characters (`aaa`) and sequential patterns (`abcd`, `1234`) reduce effective length. Bands: WEAK < 36 bits ≤ MEDIUM < 60 bits ≤ STRONG.

## Project Structure

```
ValidatePassword/
├── src/
│   └── com/zerodaytrace/validatepassword/
│       ├── PasswordStrength.java        # Entropy-based strength scoring (weak/medium/strong)
│       └── ValidatePasswordMain.java    # Entry point and validation logic
├── test/
│   └── com/zerodaytrace/validatepassword/
│       ├── PasswordStrengthTest.java           # Unit tests for the entropy strength scorer
│       ├── ValidatePasswordTest.java            # JUnit 5 unit tests for the validation methods
│       └── ValidatePasswordProgramTest.java     # End-to-end tests that run the program and check exit codes
├── build.gradle                        # Gradle build script (java + application plugins)
├── settings.gradle                     # Gradle project name
├── gradlew / gradlew.bat               # Pinned Gradle wrapper scripts
└── ValidatePassword.iml                # IntelliJ IDEA module file
```

## How It Works

`ValidatePasswordMain.isPasswordValid(String)` combines three independent checks:

| Method | Rule enforced |
| --- | --- |
| `isValidLength(password)` | Length ≥ 8 (`MIN_LENGTH`) |
| `onlyLettersAndDigits(password)` | Every character is in `a–z`, `A–Z`, or `0–9` |
| `hasAtLeastTwoDigits(password)` | Digit count ≥ 2 (`MIN_DIGITS`) |

All three constants are defined at the top of the class, so the policy can be tuned by changing `MIN_LENGTH` and/or `MIN_DIGITS`. Each check is a public static method, making them easy to reuse or unit-test individually.

## Requirements

- Java Development Kit (JDK) 8 or later
- No Gradle installation required — the bundled wrapper downloads its pinned distribution on first use
- Any IDE (the project includes an IntelliJ IDEA module file) or the command line

## Building and Running

### With Gradle (recommended)

The project ships with a pinned Gradle wrapper (Gradle 9.9.3), so no local Gradle installation is needed — every machine gets the exact same build tool:

```bash
cd ValidatePassword
./gradlew build                                  # compiles and produces build/libs/ValidatePassword.jar
java -jar build/libs/ValidatePassword.jar        # runs interactively — input is masked in a real terminal
echo Passw0rd123 | java -jar build/libs/ValidatePassword.jar   # scripted/piped input (uses the plain fallback)
```

> **Note:** Gradle's `run` task does not forward standard input to the application, so it cannot be used for interactive or piped entry — run the built jar directly instead. On Windows use `gradlew.bat build` / `java -jar ...`.

#### Updating the Gradle version

The wrapper is pinned to a specific release (currently **9.9.3**, released 2026-11-27). To upgrade, run:

```bash
./gradlew wrapper --gradle-version <version>
```

This rewrites `gradle/wrapper/gradle-wrapper.properties`; the next build downloads and uses the new distribution automatically. A global Gradle install is optional — if present, it should match the pinned version to keep builds reproducible.

### From the command line (no build tool)

```bash
cd ValidatePassword
javac -d out src/com/zerodaytrace/validatepassword/ValidatePasswordMain.java
java -cp out com.zerodaytrace.validatepassword.ValidatePasswordMain
```

### In IntelliJ IDEA

1. Open the `ValidatePassword` folder as a project.
2. Run `ValidatePasswordMain`.
3. Enter a password at the prompt.

## Testing

The three validation methods are covered by **JUnit 5** unit tests (23 test cases, including boundary checks around the minimum length and digit count). Six end-to-end tests also run the program in a separate JVM with piped input and check its exit code and output. Tests live under a top-level `test/` directory because the whole `src/` tree is registered as a main source set.

```bash
cd ValidatePassword
./gradlew test        # runs the full suite; reports land in build/reports/tests/test/index.html
```

The framework is declared in `build.gradle`:

| Dependency | Version | Why this version |
| --- | --- | --- |
| `org.junit.jupiter:junit-jupiter` | 5.11.4 | Latest JUnit 5 line that runs on JDK 8, matching the project's compatibility target |
| `org.junit.platform:junit-platform-launcher` | 1.11.4 | Required by Gradle to launch the test JVM |

No production code changes are needed to run tests — each check is a public static method and can be called directly from a test.

## Example Session

The program never echoes the password — in a real terminal it reads input with `Console.readPassword()`, so typing stays hidden, and all messages refer to the password only as valid/invalid:

```
Welcome To The Simple Validator Password Program!
************************************************* 

Please adhere to the following: 
1. A password must have at least eight characters.
2. A password must consist of only letters and digits.
3. A password must contain at least two digits. 

Input a password: ********
Password is valid.
Password strength: MEDIUM (~54 bits)
```

(The `*` marks only stand in for the hidden input — nothing is actually echoed to the screen.)

Invalid example — `abc` fails all three rules (too short, and fewer than two digits). The program reports the remaining attempts and prompts again:

```
Input a password: ***
Password is invalid.
Attempts remaining: 2

Input a password: ****
Password is invalid.
Attempts remaining: 1

Input a password: ***
Password is invalid.
Too many invalid attempts. Goodbye!
```

## Exit Codes

| Code | Meaning |
| --- | --- |
| `0` | A valid password was entered |
| `1` | All three attempts were used without a valid password |
| `2` | Input ended (end of a pipe, or Ctrl-D at the prompt) before a valid password was entered |

This makes the program usable from scripts, for example:

```bash
echo Passw0rd123 | java -jar build/libs/ValidatePassword.jar && echo accepted
```

## Notes

- Input is read from standard input via `Scanner`; the user gets up to three attempts (`MAX_ATTEMPTS`) to enter a valid password before the program exits.
- The validator only enforces basic composition rules — for real-world use you would additionally want checks against common passwords, mixed case, symbols, and secure hashing before storage.
- Validation behavior is pinned by the JUnit 5 suite: see `test/` for exact cases (e.g., non-ASCII letters are rejected because character checks use manual range comparisons).