# Task 6 — Performance Testing Using Apache JMeter (10 Marks)

**Course:** SE3002 - Software Quality Engineering (Assignment 3)  
**Application:** Student Records Web Application (Spring Boot + Embedded Tomcat)  
**Target Endpoint:** `GET http://localhost:8080/login`  
**Testing Tool:** Apache JMeter 5.6.3 (Non-GUI CLI Mode for Accurate Load Measurement)

---

## 1. Test Setup & Controlled Configuration

Load testing was conducted strictly against a **locally deployed** instance of the Student Records Web Application (`http://localhost:8080`) after a 150-request JVM/JIT warm-up phase so classloading and template caching did not skew initial measurements.

To isolate the impact of concurrency (`5` vs `20` virtual users), **all other test parameters were kept strictly identical** across both runs:

| Parameter | Configuration 1 (5 Users) | Configuration 2 (20 Users) | Consistency |
| :--- | :--- | :--- | :--- |
| **Target Endpoint** | `GET http://localhost:8080/login` | `GET http://localhost:8080/login` | Identical |
| **Concurrent Virtual Users (Threads)** | **5** | **20** | Controlled Variable (4x) |
| **Ramp-Up Period** | `1 second` | `1 second` | Identical |
| **Loop Count per User** | `200 iterations` | `200 iterations` | Identical |
| **Total HTTP Requests** | `1,000` (`5 x 200`) | `4,000` (`20 x 200`) | Proportional to Users |
| **HTTP Implementation & Keep-Alive** | `HttpClient4`, Keep-Alive `ON` | `HttpClient4`, Keep-Alive `ON` | Identical |
| **Timeouts (Connect / Response)** | `5,000 ms` / `10,000 ms` | `5,000 ms` / `10,000 ms` | Identical |
| **Response Assertion** | HTTP Status Code `== 200` | HTTP Status Code `== 200` | Identical |

---

## 2. Performance Results & Metrics Comparison

Raw sample logs (`results_5_users.csv`, `results_20_users.csv`) and JMeter dashboard aggregates (`statistics_5_users.json`, `statistics_20_users.json`) are stored in this directory alongside `StudentRecords_LoadTest.jmx`.

| Metric | 5 Virtual Users | 20 Virtual Users | Change / Delta |
| :--- | :--- | :--- | :--- |
| **Total Samples Executed** | `1,000` | `4,000` | `+3,000` (`4.00x` workload) |
| **Average Response Time** | **4.31 ms** | **9.95 ms** | **+5.64 ms (+131.0% / 2.31x)** |
| **Median Response Time (P50)** | `3.00 ms` | `5.00 ms` | `+2.00 ms (+66.7%)` |
| **90th Percentile Latency (P90)** | `7.00 ms` | `17.00 ms` | `+10.00 ms (+142.9%)` |
| **95th Percentile Latency (P95)** | `9.00 ms` | `26.00 ms` | `+17.00 ms (+188.9%)` |
| **99th Percentile Latency (P99)** | `15.99 ms` | `112.97 ms` | `+96.98 ms (+606.5%)` |
| **Min / Max Response Time** | `1 ms` / `81 ms` | `0 ms` / `376 ms` | Max increased by `+295 ms` |
| **Throughput** | **655.74 req/sec** | **1,379.31 req/sec** | **+723.57 req/sec (+110.3% / 2.10x)** |
| **Network Received Rate** | `2,054.76 KB/sec` | `4,322.08 KB/sec` | `+2,267.32 KB/sec (+110.3%)` |
| **Network Sent Rate** | `78.13 KB/sec` | `164.33 KB/sec` | `+86.20 KB/sec (+110.3%)` |
| **Error Rate (%)** | **0.00%** (`0` failed) | **0.00%** (`0` failed) | **0.00% (No degradation)** |

![JMeter Performance Comparison Chart](./JMeter_Performance_Comparison.png)

---

## 3. Explanation of Changes in Performance

1. **Average & Tail Response Time (`4.31 ms` → `9.95 ms`, `+131.0%`):**
   - Increasing concurrent load 4-fold from `5` to `20` virtual users caused average response time to more than double (`+5.64 ms`), while tail latency rose more sharply (`P95` increased from `9.00 ms` to `26.00 ms`, and `P99` from `15.99 ms` to `112.97 ms`).
   - Each `GET /login` request traverses the embedded Tomcat NIO connector, the Spring Security filter chain (`SecurityFilterChain` + CSRF token generation), `LoginController`, and server-side Thymeleaf HTML rendering (`login.html`). With `20` simultaneous threads competing for a finite number of physical CPU cores, OS thread context-switching and Tomcat worker queueing introduce waiting time before CPU execution, matching **Little's Law** ($L = \lambda \cdot W$).

2. **Throughput Scaling (`655.74 req/sec` → `1,379.31 req/sec`, `+110.3%`):**
   - System throughput more than doubled (`2.10x`) under `20` concurrent users because `5` concurrent threads did not fully saturate all CPU cores and Tomcat worker threads.
   - However, throughput scaled **sub-linearly** (`2.10x` throughput gain for a `4.00x` increase in users) because CPU utilization and shared memory/GC allocation bandwidth approached local hardware capacity as concurrency reached `20` active threads.

3. **Error Rate Stability (`0.00%` → `0.00%`):**
   - Both configurations recorded **zero HTTP or assertion errors** (`5,000 / 5,000` total requests returned `HTTP 200 OK` across both standalone runs). Embedded Apache Tomcat defaults to `server.tomcat.threads.max = 200` and `accept-count = 100`, so `20` concurrent virtual users remained comfortably within server connection and thread-pool capacity without any dropped connections or timeouts.

---

## 4. Files Included in `sqe-assignment-3/jmeter/`

- `StudentRecords_LoadTest.jmx` — Apache JMeter 5.6.3 Test Plan containing both `5` and `20` concurrent user Thread Groups, `HTTP Request Defaults`, `HTTP 200` Response Assertions, and `Summary/Aggregate Report` listeners.
- `results_5_users.csv` & `statistics_5_users.json` — Raw JMeter sample log (`1,000` samples) and summary statistics for 5 virtual users.
- `results_20_users.csv` & `statistics_20_users.json` — Raw JMeter sample log (`4,000` samples) and summary statistics for 20 virtual users.
- `JMeter_Performance_Comparison.png` — Visual comparison chart of response time percentiles, throughput, and error rate.
- `TASK6_JMeter_Performance_Testing.docx` — Formatted Word report deliverable for Task 6.
