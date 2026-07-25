# ⚡ Page Pulse - Advanced SEO & Web Page Analytics Engine

> **Digital Heroes SDE Internship Project**  
> A high-performance, production-ready web analytics and SEO evaluation service built with **Java 21**, **Spring Boot 3**, **Jsoup**, and **Vanilla HTML5/CSS/JS**.

---

## 📌 Project Overview

**Page Pulse** is an enterprise-grade backend service and web application designed to analyze target web pages in real-time. By leveraging Jsoup HTML DOM parsing and Java 21 Virtual Threads, Page Pulse inspects HTTP latency, metadata quality, heading hierarchy, image accessibility compliance, and visible word density to provide actionable insights for web developers and SEO specialists.

---

## ✨ Features

- **🚀 Real-Time Web Scraping**: Connects to target URLs via Jsoup with configurable user agents, timeouts, and redirect tracking.
- **⚡ Latency Measurement**: Accurate network round-trip time (RTT) tracking for performance auditing.
- **📊 SEO & Accessibility Metrics**:
  - **Title Tag Extraction**: Resolves page `<title>` tag with fallback handling.
  - **Meta Description Extraction**: Parses standard `<meta name="description">` and OpenGraph (`og:description`) tags.
  - **Heading Hierarchy Audit**: Counts `<h1>` elements to enforce single `<h1>` SEO best practices.
  - **Image Accessibility Compliance**: Detects `<img>` tags missing or containing empty `alt` attributes.
  - **Visible Word Density**: Excludes `<script>`, `<style>`, and HTML tag noise to calculate exact visible body text count.
- **🛡️ Strict Input Sanitization**: Validates HTTP/HTTPS schemes, host domain presence, and malformed URL structures.
- **🌐 Centralized Exception Management**: Returns RFC 7807 problem details (`ErrorResponse`) for HTTP `400`, `404`, `504`, and `500` status codes.
- **🧪 100% Test Coverage**: Full suite of unit and MockMvc integration tests using JUnit 5 and Mockito.

---

## 🏗️ Architecture

Page Pulse follows clean multi-layer architectural design principles:

```
[ Web Client / Postman ]
          │
          ▼
┌───────────────────────────────────┐
│       AnalyzeController           │ (REST Layer / HTTP Mapping)
└─────────────────┬─────────────────┘
                  │
                  ▼
┌───────────────────────────────────┐
│        AnalyzeService             │ (Business Layer / Orchestration)
└────────┬─────────────────┬────────┘
         │                 │
         ▼                 ▼
┌─────────────────┐ ┌───────────────┐
│  UrlValidator   │ │HtmlParserSvc  │ (Jsoup DOM Engine & WordCounter)
└─────────────────┘ └───────────────┘
```

### Directory Layout
```
f:/DigitalHeroes(Project)/Pagepulse/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/digitalheroes/pagepulse/
    │   │   ├── PagePulseApplication.java
    │   │   ├── config/ (AppConfig.java)
    │   │   ├── controller/ (AnalyzeController.java)
    │   │   ├── dto/ (AnalyzeRequest.java, AnalyzeResponse.java, ErrorResponse.java)
    │   │   ├── exception/ (GlobalExceptionHandler.java, Custom Exceptions)
    │   │   ├── service/ (AnalyzeService.java, HtmlParserService.java)
    │   │   └── util/ (UrlValidator.java, WordCounter.java, AppConstants.java)
    │   └── resources/
    │       ├── application.properties
    │       └── static/ (Frontend HTML/CSS/JS Assets)
    └── test/
        └── java/com/digitalheroes/pagepulse/ (Unit & Integration Tests)
```

---

## 📡 API Specification

### Endpoint: Analyze Single Web Page

`POST /api/analyze`

#### Request Headers
| Header | Value |
|---|---|
| `Content-Type` | `application/json` |

#### Request Payload
```json
{
  "url": "https://example.com"
}
```

#### Success Response (`HTTP 200 OK`)
```json
{
  "status": 200,
  "responseTime": 142,
  "title": "Example Domain",
  "metaDescription": "This domain is for use in illustrative examples in documents.",
  "h1Count": 1,
  "imagesWithoutAlt": 0,
  "wordCount": 125
}
```

#### Error Response Example (`HTTP 400 Bad Request`)
```json
{
  "timestamp": "2026-07-25T12:52:06",
  "status": 400,
  "message": "URL must start with http:// or https:// protocol scheme.",
  "path": "/api/analyze"
}
```

---

## 🛠️ Installation

### Prerequisites
- **Java SE Development Kit (JDK)**: 21 or higher
- **Apache Maven**: 3.8+
- **Git**: Installed

### Step 1: Clone Repository
```bash
git clone https://github.com/DigitalHeroes/pagepulse.git
cd pagepulse
```

---

## 🚀 Run Steps

### Step 1: Build Application
```bash
mvn clean package -DskipTests=false
```

### Step 2: Launch Spring Boot Server
```bash
mvn spring-boot:run
```
or execute the compiled JAR directly:
```bash
java -jar target/pagepulse-0.0.1-SNAPSHOT.jar
```

The application will start on **`http://localhost:8080`**.

---

## 🧪 Testing

Execute the comprehensive JUnit 5 and Mockito test suite:

```bash
mvn test
```

### Included Test Classes
- **`AnalyzeControllerTest`**: Spring `MockMvc` API endpoint testing (200 OK, 400 Bad Request, 504 Timeout).
- **`AnalyzeServiceTest`**: Business orchestration unit tests.
- **`HtmlParserServiceTest`**: DOM parsing and extraction tests.
- **`UrlValidatorTest`**: HTTP/HTTPS scheme and malformed URL validation tests.
- **`WordCounterTest`**: Text extraction, Large HTML performance, and script/style stripping tests.

---

## 📦 Deployment

### Docker Deployment

#### 1. Create `Dockerfile`
```dockerfile
FROM eclipse-temurin:21-jdk-alpine
VOLUME /tmp
COPY target/pagepulse-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
EXPOSE 8080
```

#### 2. Build & Run Container
```bash
docker build -t pagepulse:latest .
docker run -p 8080:8080 pagepulse:latest
```

---

## 🔮 Future Improvements

1. **Batch Concurrency**: Add native Virtual Thread execution pool for analyzing up to 50 URLs concurrently (`POST /api/analyze/batch`).
2. **SEO Score Algorithm**: Expand rule engine to calculate weighted numerical SEO health scores (0-100).
3. **Broken Link Checker**: Asynchronously ping all extracted hyperlink hrefs to detect broken 404 links.
4. **Persistent History**: Store past page analysis reports in PostgreSQL / H2 database for historical trend analysis.
