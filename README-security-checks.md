# Security Checks

Security and accessibility testing basics (Week 12, Day 2): a small intentionally vulnerable demo server, automated security regression tests, and a manual Lighthouse accessibility audit.

> **Safety:** The demo server is intentionally insecure and runs only on `localhost`. Never run it on a public network, and only test systems you own or have written permission to test.

## What this project covers

| Area | What I did |
|---|---|
| OWASP Top 10 (2025) | Learned the main risk categories (injection, broken access control, security misconfiguration, and others) |
| Security regression tests | Wrote 8 automated tests against a local demo server |
| SQL injection | Demonstrated string-built SQL versus parameterized queries |
| Accessibility | Ran a Lighthouse audit on a demo site and wrote a defect report |

## Tech stack

| Tool | Purpose |
|---|---|
| Java 17+ | Demo server and tests |
| Maven | Build and dependencies |
| TestNG | Test runner |
| Chrome Lighthouse | Accessibility audit |

## Project structure

```
security-checks/
├── pom.xml
├── README.md
└── src/
    ├── main/java/...
    │   ├── SecurityDemoServer.java    # local demo server (intentionally vulnerable)
    │   └── SqlInjectionDemo.java      # vulnerable vs parameterized query demo
    └── test/java/...
        └── SecurityRegressionTests.java   # 8 security checks
```

Adjust the paths if your package folders differ.

## How to run

```bash
cd security-checks
mvn clean test
```

Run one class only:
```bash
mvn test -Dtest=SecurityRegressionTests
```

## What the tests check

The 8 tests check basic security behaviour of the demo server, for example input handling, authorization and response headers. Some of them are **designed to fail** against the vulnerable version of the server. A failing test here means the test found a real weakness, which is the point of the exercise.

| Version of the server | Expected result |
|---|---|
| Vulnerable (as provided) | 5 pass, 3 fail |
| Fixed (exercise 4) | all 8 pass |

Update this table after you fix the server and re-run.

## Results

Fill in after your own runs:

| Item | Result |
|---|---|
| Date run | |
| Tests run / passed / failed | |
| Failing tests and the weakness each one found | |
| Lighthouse accessibility score (before) | |
| Lighthouse accessibility score (after fixes) | |

## Accessibility audit (Lighthouse)

1. Open the demo site in Chrome.
2. Press F12, open the **Lighthouse** tab.
3. Select **Accessibility** and click **Analyze page load**.
4. Record the score and the failed audits (for example missing image alt text, low color contrast, missing form labels).
5. Write each issue as a defect: page, steps, expected, actual, severity, and the WCAG criterion if known.

Automated tools find only part of the issues. Manual checks such as keyboard-only navigation and screen reader testing are still needed.

## What I learned

- The most common web risks and how a tester spots them.
- Why parameterized queries stop SQL injection, while string concatenation does not.
- How to turn a security finding into a repeatable regression test.
- How to read a Lighthouse report, and what it can't catch.

## Notes

- Do not commit real passwords, tokens or keys.
- The vulnerable code is for learning only. Do not copy it into real applications.
