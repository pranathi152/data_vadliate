# HR Data Validator & Health Dashboard

A web-based HR CSV validation application built with **Java 17, Spring Boot, Thymeleaf, Apache Commons CSV and Chart.js**. This version replaces the earlier single-file Java Swing desktop interface with a layered Spring Boot web application.

## Features

- Upload CSV files through a browser (up to 10 MB).
- Load a built-in messy sample dataset.
- Validate Name, Email, 10-digit Phone, 12-digit Aadhaar, Date of Joining, Department and duplicate Employee ID.
- Support several common date formats: `yyyy-MM-dd`, `dd/MM/yyyy`, `MM/dd/yyyy`, and `dd-MM-yyyy`.
- Display a clear validation status and row-level reasons.
- Mask Aadhaar as `XXXX-XXXX-1234` in the dashboard and both exports.
- Handle missing required columns without crashing; retain additional/unexpected columns.
- Dashboard metrics: total, valid, invalid and data-quality percentage.
- Department-wise chart.
- Download valid records and invalid-row error report as CSV.
- Basic spreadsheet-formula injection protection in exported text fields.
- JUnit tests for valid rows, Aadhaar masking and duplicate IDs.

## Requirements

- JDK 17 or later
- Apache Maven 3.9+ (or compatible Maven installation)
- Internet connection for the first Maven build to download dependencies

## Run the application

1. Extract the ZIP file.
2. Open the extracted `hr-data-validator-springboot` folder in IntelliJ IDEA, Eclipse, or VS Code.
3. From a terminal in that folder, run:

   ```bash
   mvn spring-boot:run
   ```

4. Open **http://localhost:8080** in your browser.
5. Select **Load sample messy CSV** or upload your own CSV.

To build an executable JAR:

```bash
mvn clean package
java -jar target/hr-data-validator-1.0.0.jar
```

To run tests:

```bash
mvn test
```

## Project structure

```text
hr-data-validator-springboot/
├── pom.xml
├── README.md
├── sample_messy_hr.csv
└── src/
    ├── main/
    │   ├── java/com/hrvalidator/
    │   │   ├── HrDataValidatorApplication.java
    │   │   ├── controller/
    │   │   │   └── DashboardController.java
    │   │   ├── model/
    │   │   │   ├── DashboardSummary.java
    │   │   │   └── ValidationResult.java
    │   │   └── service/
    │   │       ├── CsvService.java
    │   │       └── ValidationService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/css/styles.css
    │       └── templates/index.html
    └── test/java/com/hrvalidator/service/
        └── ValidationServiceTest.java
```

## How the code is separated

- **Controller**: receives browser requests, manages the session and sends data to the page.
- **Service**: `CsvService` reads and writes CSV files; `ValidationService` contains deterministic business rules and dashboard calculations.
- **Model**: `ValidationResult` stores each row and its validation errors; `DashboardSummary` stores dashboard totals.
- **Template and CSS**: Thymeleaf renders dynamic data; CSS contains the page styling.
- **Test**: checks important validation behaviour.

## Expected columns

The validator checks these column names (case-insensitive and whitespace-normalized):

`Name, Email, Phone, Aadhaar, Date of Joining, Department, Employee ID`

Additional columns are preserved in the table and exports. Missing required columns are reported in each row's validation errors.

## Privacy and production notes

- The sample data is synthetic. Do not use real Aadhaar numbers for demos.
- Aadhaar values are used in memory for format validation and are masked before display/export.
- This starter stores the current upload's validation results in the user's HTTP session; it does not write employee records to a database.
- Before production deployment, add authentication/authorization, HTTPS, CSRF protection review, secure session settings, audit logging, retention controls, file-content limits, malware scanning and a documented Aadhaar-handling policy. Do not treat format validation as proof that an Aadhaar number is genuine or belongs to a person.

## Demo flow

1. Start the application and load the sample dataset.
2. Point out the valid/invalid metrics and department chart.
3. Show an invalid row and its specific reasons.
4. Show that Aadhaar is masked.
5. Download the clean records CSV and error report CSV.
6. Upload a CSV with a missing required column to demonstrate graceful handling.
