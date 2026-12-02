# SQE Assignment 3 — Student Records Web Application Testing

This folder contains the testing work and evidence for **SE3002: Software Quality Engineering — Assignment 3**, using the Spring Boot **Student Records Web Application**.

The instructions below reproduce the implemented **Task 4 (Selenium)** and **Task 5 (Postman)** tests. Task 6 (JMeter) has its own detailed guide linked below. For application setup and database initialization, also see the [main project README](../README.md).

## 1. Prerequisites

- **Java 17**, Maven wrapper (included as \`mvnw\`), and **MySQL** for the Spring Boot application.
- **Node.js and npm** for Selenium JavaScript tests.
- **Google Chrome** for Selenium WebDriver.
- **Postman** desktop app for the HTTP request collection.
- A running application at **http://localhost:8080**.
- An existing **administrator** account for protected student-record routes.

Run commands from the repository root (the directory containing \`pom.xml\` and \`mvnw\`). The \`sqe-assignment-3\` folder is **inside** that root.

## 2. Start the application (Ubuntu/Linux)

Open **Terminal 1** in the repository root:

\`\`\`bash
sudo systemctl start mysql

export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"

read -rsp "MySQL student_app password: " DB_PASSWORD
echo
export DB_PASSWORD

./mvnw spring-boot:run
\`\`\`

The application should start on port **8080**. Open **http://localhost:8080/login** to confirm it is accessible.

**Database setup:** The project uses database \`scd_records\` and user \`student_app\`. If this is a fresh installation, follow \`database/setup.sql\` instructions in the [main README](../README.md). The main README also explains \`ADMIN_PASSWORD\` for first-time administrator initialization. Keep Terminal 1 running throughout the tests.

## 3. Task 4 — Selenium automated UI testing

**Location:** [\`selenium/\`](./selenium/)

### 3.1 Install dependencies

Open **Terminal 2** in the repository root:

\`\`\`bash
cd sqe-assignment-3/selenium
npm ci
\`\`\`

The test scripts use **JavaScript**, \`selenium-webdriver\`, Chrome, Node's \`assert\` module, and explicit waits.

### 3.2 Supply test credentials

Use a valid administrator account with access to \`/students\`:

\`\`\`bash
read -rp "Test username: " TEST_USERNAME
read -rsp "Test password: " TEST_PASSWORD
echo
export TEST_USERNAME TEST_PASSWORD
\`\`\`

Do **not** put real passwords in test files or commit them to GitHub. The negative-login test uses its own intentionally invalid credentials.

### 3.3 Verify required search test data

\`student-search.test.js\` specifically expects **registration number \`24P-0008\`** with student name **\`Shahzad\`** in the database. Add or restore this record through the application before running SEL-03 if it is missing; otherwise that test will fail even when the search feature works.

### 3.4 Execute the three scripts

From \`sqe-assignment-3/selenium/\`:

\`\`\`bash
node invalid-login.test.js
node valid-login.test.js
node student-search.test.js
\`\`\`

| ID | Test | Verification |
| --- | --- | --- |
| **SEL-01** | Invalid login (negative) | Redirect to \`/login?error\` and an invalid-credentials error message |
| **SEL-02** | Valid login (positive) | Successful navigation to \`/students\` |
| **SEL-03** | Live student search (positive) | Exactly one matching row, with name \`Shahzad\` and registration \`24P-0008\` |

Each script opens Chrome, interacts with page elements, uses explicit waits, prints **PASS/FAIL**, and closes the browser using \`driver.quit()\`. A failed assertion or runtime error sets a nonzero process exit code.

**Recorded evidence:** [\`selenium/results/selenium-results.log\`](./selenium/results/selenium-results.log) contains a previous run with **3/3 PASS**. This is recorded evidence, not a guarantee that a new run will pass with changed database contents.

**Note:** The current \`package.json\` has a placeholder \`npm test\` command. Use the three \`node ...test.js\` commands above, not \`npm test\`.

## 4. Task 5 — Postman HTTP/API testing

**Location:** [\`postman/\`](./postman/)

Import the exported [\`SQE Assignment-3.postman_collection.json\`](./postman/SQE%20Assignment-3.postman_collection.json) into Postman (**Import → File**).

The application uses **Spring MVC, HTML pages, session authentication, and CSRF protection**, rather than a JSON REST API. Therefore the GET test expects **HTTP 200 + HTML**, while successful create/update/delete handlers normally return **HTTP 302 redirects**.

### 4.1 Log in within Postman (required)

Browser login cookies are **not automatically shared** with Postman. To use the protected \`/students\` endpoints, authenticate within Postman using temporary helper requests:

1. Create a temporary **GET \`http://localhost:8080/login\`** request and send it. Postman retains the session cookie in its cookie jar.
2. Add the following script to that request's **Tests / Post-response** tab and send it again to capture the CSRF token:

\`\`\`javascript
const csrfInput = pm.response.text().match(
  /<input\b[^>]*\bname=["']_csrf["'][^>]*>/i
);
if (!csrfInput) throw new Error("CSRF input not found in HTML");
const token = csrfInput[0].match(/\bvalue=["']([^"']+)["']/i);
if (!token) throw new Error("CSRF value not found");
pm.globals.set("sqeFreshCsrfToken", token[1]);
\`\`\`

3. Create a temporary **POST \`http://localhost:8080/login\`** request with **Body → x-www-form-urlencoded**: \`username\` = your administrator username, \`password\` = your administrator password, and \`_csrf\` = \`{{sqeFreshCsrfToken}}\`. Send it using the same Postman cookie jar. A successful login normally redirects to \`/students\`.
4. Create a temporary **GET \`http://localhost:8080/students/new\`** request. Add the **same Tests / Post-response script** above and send it to refresh \`sqeFreshCsrfToken\` **after login**. Confirm that the response is the authenticated student form, not the login page.

**Important:** These temporary login/token helper requests are **not included** in the exported four-request collection. The collection refers to \`{{sqeFreshCsrfToken}}\`, which must be populated before running it. A CSRF token is session-specific; obtain a fresh one after a new login/session.

### 4.2 Run the exported collection in order

In Postman, disable **Automatically follow redirects** for the state-changing requests **PM-02, PM-03, PM-04**, so the test scripts can inspect the original **302** responses. Keep the authenticated session/cookies.

| ID | Method and endpoint | Expected checks |
| --- | --- | --- |
| **PM-01** | \`GET /students?keyword=SQE-NO-MATCH-99999\` | 200; HTML contains \`No students found.\`; HTML Content-Type |
| **PM-02** | \`POST /students\` | 302; \`Location: /students\` |
| **PM-03** | \`PUT /students/24P-3102/update\` | 302; \`Location: /students\` |
| **PM-04** | \`DELETE /students/24P-3102/delete\` | 302; \`Location: /students\` |

The supplied collection creates a temporary student **\`24P-3102\` (Ahmed Raza)**, updates that record, and then deletes it. Ensure this registration number **does not already exist** before running PM-02. Run requests in the listed order; PM-03 and PM-04 depend on the student created by PM-02.

The exported collection sends CSRF as a form parameter for POST and an \`X-CSRF-TOKEN\` header for PUT/DELETE. Postman's cookie jar must preserve the authenticated session. Use **Run collection** and inspect each assertion result.

### 4.3 Recorded Postman evidence and limits

- [\`SQE Assignment-3.postman_test_run.json\`](./postman/SQE%20Assignment-3.postman_test_run.json) records **4 requests, 9 passed assertions, 0 failed**.
- The automated Postman assertions check **HTTP status**, **redirect Location**, and (for PM-01) **HTML response content/type**.
- **302 alone does not prove database persistence.** Verify the created and updated student in the application UI (or database) before the final delete if persistence evidence is required.
- If you see **403 Forbidden**, check session login and the fresh CSRF token. If you see an unexpected **200** instead of **302**, disable automatic redirect following. If create fails, confirm the test registration number is not already in use.

## 5. Task 6 — JMeter performance testing

The JMeter test plan, measured results, and explanation are documented separately in [\`jmeter/TASK6_JMeter_Performance_Testing.md\`](./jmeter/TASK6_JMeter_Performance_Testing.md). That task compares **5 vs 20 virtual users** on \`GET /login\`. See the linked guide and \`jmeter/\` artifacts rather than treating the Selenium/Postman results as performance measurements.

## 6. Evidence and GitHub workflow

- **Selenium scripts:** \`selenium/*.test.js\`; recorded results: \`selenium/results/selenium-results.log\`.
- **Postman collection:** \`postman/SQE Assignment-3.postman_collection.json\`; recorded run: \`postman/SQE Assignment-3.postman_test_run.json\`.
- **JMeter:** test plan, raw results, and performance report under \`jmeter/\`.
- The testing work is tracked in this repository with Git branches, commits, and pull requests. Team contributions and the remaining assignment tasks should be documented using their actual committed artifacts.

### Quick troubleshooting

| Problem | Check |
| --- | --- |
| Connection refused / browser cannot open localhost:8080 | Spring Boot is still running in Terminal 1 |
| Database connection error | MySQL service, \`scd_records\`, and \`DB_PASSWORD\` |
| SEL-02 / SEL-03 login fails | \`TEST_USERNAME\` and \`TEST_PASSWORD\` are valid administrator credentials |
| SEL-03 expected student not found | \`24P-0008\` / \`Shahzad\` exists in the database |
| Postman 403 | Authenticated Postman session and fresh \`sqeFreshCsrfToken\` |
| Postman wrong status / unexpected 200 | Disable redirect following for PM-02 to PM-04 |
| PM-02 cannot create student | Test record \`24P-3102\` may already exist |

**Security:** Never commit actual passwords, session cookies, or CSRF tokens. The Postman helpers above are local setup steps, not repository secrets.
