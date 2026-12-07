# ValidatePassword

A simple console program written in Java that checks whether a user-entered password meets basic strength rules.

## Overview

The program prompts the user for a password and reports whether it is valid or invalid based on three conditions:

1. **Length** — A password must have at least **eight characters**.
2. **Character set** — A password may consist of only **letters and digits** (no spaces, symbols, etc.).
3. **Digits** — A password must contain at least **two digits**.

## Project Structure

```
ValidatePassword/
├── src/
│   └── com/zerodaytrace/validatepassword/
│       └── ValidatePasswordMain.java   # Entry point and validation logic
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
- Any IDE (the project includes an IntelliJ IDEA module file) or the command line — no external dependencies

## Building and Running

### From the command line

```bash
cd ValidatePassword
javac -d out src/com/zerodaytrace/validatepassword/ValidatePasswordMain.java
java -cp out com.zerodaytrace.validatepassword.ValidatePasswordMain
```

### In IntelliJ IDEA

1. Open the `ValidatePassword` folder as a project.
2. Run `ValidatePasswordMain`.
3. Enter a password at the prompt.

## Example Session

```
Welcome To The Simple Validator Password Program!
*************************************************

Please adhere to the following:
1. A password must have at least eight characters.
2. A password must consist of only letters and digits.
3. A password must contain at least two digits.

Input a password: Passw0rd123
Password is valid: Passw0rd123
```

Invalid example — `abc` fails all three rules (too short, and fewer than two digits):

```
Input a password: abc
Password is invalid: abc
```

## Notes

- Input is read from standard input via `Scanner`; the program accepts one password per run.
- The validator only enforces basic composition rules — for real-world use you would additionally want checks against common passwords, mixed case, symbols, and secure hashing before storage.