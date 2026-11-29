# Task 2 — Basic White-Box Testing (10 Marks)

**Course:** SE3002 - Software Quality Engineering (Assignment 3)  
**Application:** Student Records Web Application (Spring Boot + MySQL)  
**Selected Function:** `RegistrationService.register(String username, String password, String confirmPassword)`  
**Source File:** `src/main/java/com/scd/studentrecords/RegistrationService.java` (Lines 22–82)

---

## 1. Selected Function & Justification

The `register(...)` method in `RegistrationService` was selected for white-box basis path testing because it encapsulates multi-stage backend validation, compound short-circuit boolean predicates (`||`), repository state checks, password hashing, and exception handling (`try-catch` for `DuplicateKeyException`).

### Annotated Source Code Mapped to CFG Nodes

```java
// [N1] Method Entry
public void register(String username,
                     String password,
                     String confirmPassword) {

    // [N2: username == null] || [N3: username.isBlank()]
    if (username == null || username.isBlank()) {
        // [N4]
        throw new IllegalArgumentException("Username is required.");
    }

    // [N5]
    username = username.strip();

    // [N6]
    if (!username.matches("[a-zA-Z0-9_]{3,30}")) {
        // [N7]
        throw new IllegalArgumentException(
            "Username must contain 3-30 letters, numbers or underscores."
        );
    }

    // [N8: password == null] || [N9: password.length() < 8]
    if (password == null || password.length() < 8) {
        // [N10]
        throw new IllegalArgumentException(
            "Password must contain at least 8 characters."
        );
    }

    // [N11]
    if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
        // [N12]
        throw new IllegalArgumentException("Password is too long.");
    }

    // [N13: !hasUpper] || [N14: !hasLower] || [N15: !hasDigit]
    if (!password.matches("(?s).*[A-Z].*")
            || !password.matches("(?s).*[a-z].*")
            || !password.matches("(?s).*[0-9].*")) {
        // [N16]
        throw new IllegalArgumentException(
            "Password must contain uppercase, lowercase and numeric characters."
        );
    }

    // [N17]
    if (!password.equals(confirmPassword)) {
        // [N18]
        throw new IllegalArgumentException("Passwords do not match.");
    }

    // [N19]
    if (userRepository.existsByUsername(username)) {
        // [N20]
        throw new IllegalArgumentException("Username already exists.");
    }

    // [N21]
    String encodedPassword = passwordEncoder.encode(password);

    try {
        // [N22: try registerUser(...) -> Normal or DuplicateKeyException]
        userRepository.registerUser(username, encodedPassword);
    } catch (DuplicateKeyException ex) {
        // [N23]
        throw new IllegalArgumentException("Username already exists.");
    }
    // [N24] Normal Return -> [N25] Unified Method Exit
}
```

### CFG Node Mapping Table (`N = 25` Nodes, `E = 36` Edges)

| Node | Type | Source Line(s) | Code / Predicate Condition | Outgoing Edge(s) |
| :--- | :--- | :--- | :--- | :--- |
| **N1** | Entry | 22–24 | `register(username, password, confirmPassword)` | `N1 -> N2` |
| **N2** | Decision (D1) | 26a | `username == null` | `T -> N4`, `F -> N3` |
| **N3** | Decision (D2) | 26b | `username.isBlank()` | `T -> N4`, `F -> N5` |
| **N4** | Throw | 27–29 | `throw IllegalArgumentException("Username is required.")` | `N4 -> N25` |
| **N5** | Statement | 32 | `username = username.strip();` | `N5 -> N6` |
| **N6** | Decision (D3) | 34 | `!username.matches("[a-zA-Z0-9_]{3,30}")` | `T -> N7`, `F -> N8` |
| **N7** | Throw | 35–37 | `throw IllegalArgumentException("Username must contain 3-30...")` | `N7 -> N25` |
| **N8** | Decision (D4) | 40a | `password == null` | `T -> N10`, `F -> N9` |
| **N9** | Decision (D5) | 40b | `password.length() < 8` | `T -> N10`, `F -> N11` |
| **N10** | Throw | 41–43 | `throw IllegalArgumentException("Password must contain at least 8...")` | `N10 -> N25` |
| **N11** | Decision (D6) | 46 | `password.getBytes(UTF_8).length > 72` | `T -> N12`, `F -> N13` |
| **N12** | Throw | 47–49 | `throw IllegalArgumentException("Password is too long.")` | `N12 -> N25` |
| **N13** | Decision (D7) | 52 | `!password.matches("(?s).*[A-Z].*")` | `T -> N16`, `F -> N14` |
| **N14** | Decision (D8) | 53 | `!password.matches("(?s).*[a-z].*")` | `T -> N16`, `F -> N15` |
| **N15** | Decision (D9) | 54 | `!password.matches("(?s).*[0-9].*")` | `T -> N16`, `F -> N17` |
| **N16** | Throw | 56–58 | `throw IllegalArgumentException("Password must contain uppercase...")` | `N16 -> N25` |
| **N17** | Decision (D10) | 61 | `!password.equals(confirmPassword)` | `T -> N18`, `F -> N19` |
| **N18** | Throw | 62–64 | `throw IllegalArgumentException("Passwords do not match.")` | `N18 -> N25` |
| **N19** | Decision (D11) | 67 | `userRepository.existsByUsername(username)` | `T -> N20`, `F -> N21` |
| **N20** | Throw | 68–70 | `throw IllegalArgumentException("Username already exists.")` | `N20 -> N25` |
| **N21** | Statement | 73 | `encodedPassword = passwordEncoder.encode(password);` | `N21 -> N22` |
| **N22** | Decision (D12) | 75–76 | `try { userRepository.registerUser(username, encodedPassword); }` | `Ex -> N23`, `Ok -> N24` |
| **N23** | Catch / Throw | 77–80 | `catch (DuplicateKeyException) -> throw IllegalArgumentException(...)` | `N23 -> N25` |
| **N24** | Return | 82 | Normal method completion (`return;`) | `N24 -> N25` |
| **N25** | Exit | 82 | Unified Method Exit (Single-Exit sink node) | — |

---

## 2. Control Flow Graph (CFG)

![Control Flow Graph - RegistrationService.register()](./CFG_RegistrationService_register.png)

---

## 3. Cyclomatic Complexity Calculation

Using McCabe's Cyclomatic Complexity metrics (where compound short-circuit `||` conditions are decomposed into atomic binary predicate nodes):

- **Total Nodes ($N$):** `25` (`N1` to `N25`)
- **Total Directed Edges ($E$):** `36` (`12` binary decisions $\times 2 = 24$ edges + `3` sequential statement/entry edges + `9` exit-bound throw/return edges = `36`)
- **Binary Predicate / Decision Nodes ($D$):** `12` (`N2, N3, N6, N8, N9, N11, N13, N14, N15, N17, N19, N22`)
- **Connected Components ($P$):** `1`
- **Planar Regions ($R$):** `12` enclosed regions (`R1`–`R12`) + `1` outer unbounded region (`R13`) = `13`

| Method | Formula | Substitution | Result $V(G)$ |
| :--- | :--- | :--- | :--- |
| **1. Edges & Nodes Formula** | $V(G) = E - N + 2P$ | $36 - 25 + 2(1)$ | **13** |
| **2. Predicate Nodes Formula** | $V(G) = D + 1$ | $12 + 1$ | **13** |
| **3. Planar Regions Formula** | $V(G) = R$ | $12 \text{ (enclosed)} + 1 \text{ (outer)}$ | **13** |

> **Note on Compound Predicates:** Following McCabe's strict condition-level CFG decomposition for Java's short-circuit `||` operator, compound `if` statements on lines 26 (`2` conditions), 40 (`2` conditions), and 52–54 (`3` conditions) are modeled as individual binary predicate nodes (`D = 12`, `V(G) = 13`). *(If compound `if` statements were instead grouped as coarse block-level decisions without splitting `||`, there would be `8` block decisions and `V(G) = 9`, whose paths form a strict subset of the 13 basis paths tested below.)*

---

## 4. Independent Execution Paths (Basis Path Set)

Because $V(G) = 13$, the basis set contains **13 linearly independent execution paths**. Each path introduces at least one new edge not traversed by prior paths, achieving **100% Node Coverage (`25/25`)** and **100% Branch/Edge Coverage (`36/36`)**:

| Path ID | Branch Condition Triggered | Exact Node Sequence | Newly Covered Edge(s) |
| :--- | :--- | :--- | :--- |
| **P1** | `username == null` is True | `N1 -> N2(T) -> N4 -> N25` | `(N1,N2), (N2,N4), (N4,N25)` |
| **P2** | `username.isBlank()` is True | `N1 -> N2(F) -> N3(T) -> N4 -> N25` | `(N2,N3), (N3,N4)` |
| **P3** | `!username.matches(...)` is True | `N1 -> N2(F) -> N3(F) -> N5 -> N6(T) -> N7 -> N25` | `(N3,N5), (N5,N6), (N6,N7), (N7,N25)` |
| **P4** | `password == null` is True | `N1 -> N2(F) -> N3(F) -> N5 -> N6(F) -> N8(T) -> N10 -> N25` | `(N6,N8), (N8,N10), (N10,N25)` |
| **P5** | `password.length() < 8` is True | `N1 -> ... -> N6(F) -> N8(F) -> N9(T) -> N10 -> N25` | `(N8,N9), (N9,N10)` |
| **P6** | `password UTF-8 bytes > 72` is True | `N1 -> ... -> N9(F) -> N11(T) -> N12 -> N25` | `(N9,N11), (N11,N12), (N12,N25)` |
| **P7** | Missing uppercase `[A-Z]` | `N1 -> ... -> N11(F) -> N13(T) -> N16 -> N25` | `(N11,N13), (N13,N16), (N16,N25)` |
| **P8** | Missing lowercase `[a-z]` | `N1 -> ... -> N13(F) -> N14(T) -> N16 -> N25` | `(N13,N14), (N14,N16)` |
| **P9** | Missing digit `[0-9]` | `N1 -> ... -> N14(F) -> N15(T) -> N16 -> N25` | `(N14,N15), (N15,N16)` |
| **P10** | `!password.equals(confirmPassword)` | `N1 -> ... -> N15(F) -> N17(T) -> N18 -> N25` | `(N15,N17), (N17,N18), (N18,N25)` |
| **P11** | `existsByUsername(username)` is True | `N1 -> ... -> N17(F) -> N19(T) -> N20 -> N25` | `(N17,N19), (N19,N20), (N20,N25)` |
| **P12** | `registerUser()` throws `DuplicateKeyEx` | `N1 -> ... -> N19(F) -> N21 -> N22(Ex) -> N23 -> N25` | `(N19,N21), (N21,N22), (N22,N23), (N23,N25)` |
| **P13** | All checks pass (Valid Registration) | `N1 -> ... -> N19(F) -> N21 -> N22(Ok) -> N24 -> N25` | `(N22,N24), (N24,N25)` |

---

## 5. White-Box Test Cases Covering All Identified Paths

Unit test suite location: `src/test/java/com/scd/studentrecords/RegistrationServiceWhiteBoxTest.java`

| Test ID | Path | Inputs (`username`, `password`, `confirmPassword`) & Mock Repository State | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **WB-TC-01** | **P1** | `username = null`, `password = "ValidPass1"`, `confirm = "ValidPass1"` | Throws `IllegalArgumentException`: `"Username is required."` | Threw `IllegalArgumentException("Username is required.")` | **PASS** |
| **WB-TC-02** | **P2** | `username = "   "`, `password = "ValidPass1"`, `confirm = "ValidPass1"` | Throws `IllegalArgumentException`: `"Username is required."` | Threw `IllegalArgumentException("Username is required.")` | **PASS** |
| **WB-TC-03** | **P3** | `username = "ab"` *(2 chars < 3)*, `password = "ValidPass1"`, `confirm = "ValidPass1"` | Throws `IllegalArgumentException`: `"Username must contain 3-30 letters, numbers or underscores."` | Threw `IllegalArgumentException("Username must contain 3-30 letters, numbers or underscores.")` | **PASS** |
| **WB-TC-04** | **P4** | `username = "atiq_01"`, `password = null`, `confirm = null` | Throws `IllegalArgumentException`: `"Password must contain at least 8 characters."` | Threw `IllegalArgumentException("Password must contain at least 8 characters.")` | **PASS** |
| **WB-TC-05** | **P5** | `username = "atiq_01"`, `password = "Abc1234"` *(7 chars)*, `confirm = "Abc1234"` | Throws `IllegalArgumentException`: `"Password must contain at least 8 characters."` | Threw `IllegalArgumentException("Password must contain at least 8 characters.")` | **PASS** |
| **WB-TC-06** | **P6** | `username = "atiq_01"`, `password = "Aa1" + "x"*70` *(73 bytes > 72)*, `confirm = same` | Throws `IllegalArgumentException`: `"Password is too long."` | Threw `IllegalArgumentException("Password is too long.")` | **PASS** |
| **WB-TC-07** | **P7** | `username = "atiq_01"`, `password = "validpass1"` *(no uppercase)*, `confirm = "validpass1"` | Throws `IllegalArgumentException`: `"Password must contain uppercase, lowercase and numeric characters."` | Threw `IllegalArgumentException("Password must contain uppercase, lowercase and numeric characters.")` | **PASS** |
| **WB-TC-08** | **P8** | `username = "atiq_01"`, `password = "VALIDPASS1"` *(no lowercase)*, `confirm = "VALIDPASS1"` | Throws `IllegalArgumentException`: `"Password must contain uppercase, lowercase and numeric characters."` | Threw `IllegalArgumentException("Password must contain uppercase, lowercase and numeric characters.")` | **PASS** |
| **WB-TC-09** | **P9** | `username = "atiq_01"`, `password = "ValidPassOnly"` *(no digit)*, `confirm = "ValidPassOnly"` | Throws `IllegalArgumentException`: `"Password must contain uppercase, lowercase and numeric characters."` | Threw `IllegalArgumentException("Password must contain uppercase, lowercase and numeric characters.")` | **PASS** |
| **WB-TC-10** | **P10** | `username = "atiq_01"`, `password = "ValidPass1"`, `confirm = "Different1"` | Throws `IllegalArgumentException`: `"Passwords do not match."` | Threw `IllegalArgumentException("Passwords do not match.")` | **PASS** |
| **WB-TC-11** | **P11** | `username = "atiq_01"`, `password = "ValidPass1"`, `confirm = "ValidPass1"`, `existsByUsername = true` | Throws `IllegalArgumentException`: `"Username already exists."` | Threw `IllegalArgumentException("Username already exists.")` | **PASS** |
| **WB-TC-12** | **P12** | `username = "atiq_01"`, `password = "ValidPass1"`, `confirm = "ValidPass1"`, `exists = false`, `registerUser -> DuplicateKeyException` | Throws `IllegalArgumentException`: `"Username already exists."` | Threw `IllegalArgumentException("Username already exists.")` | **PASS** |
| **WB-TC-13** | **P13** | `username = "  atiq_01  "`, `password = "ValidPass1"`, `confirm = "ValidPass1"`, `exists = false` | Strips username to `"atiq_01"`, encodes password, calls `registerUser("atiq_01", encoded)` without error | User `"atiq_01"` saved with encoded password `"ENC(ValidPass1)"` | **PASS** |
