# Equipment Reservation System – Software Testing

## 📌 Project Overview

This project focuses on software testing and quality assurance for a Java-based equipment reservation management system.

The main objective is to validate the application's business rules, detect potential errors, and ensure the reliability of reservation operations through automated testing.

The project uses Maven for test execution, JUnit 5 for writing test cases, and JaCoCo for measuring code coverage.

## 🎯 Testing Objectives

- Verify the correctness of reservation operations.
- Validate business rules and input constraints.
- Detect invalid reservation scenarios.
- Test exception handling.
- Prevent overlapping equipment reservations.
- Ensure accurate pricing calculations.
- Measure test coverage and evaluate software quality.

## 🧪 Testing Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Application and test development |
| JUnit 5 | Automated unit testing |
| Mockito | Mocking support for unit tests |
| Maven | Test execution and build automation |
| Maven Surefire | Automated test execution |
| JaCoCo | Code coverage analysis |

## 🔍 Test Scenarios

The test suite covers several reservation scenarios:

- Required parameter validation.
- Null, empty, and invalid input handling.
- Reservation date validation.
- Maximum reservation duration.
- Student reservation limits.
- Equipment availability validation.
- Overlapping reservation detection.
- Rental price and security deposit calculations.
- Exception handling.

## 📂 Project Structure

```text
equipment-reservation-testing/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/reservation/
│   │           ├── exception/
│   │           ├── model/
│   │           └── service/
│   └── test/
│       └── java/
│           └── com/reservation/
│               └── ReservationServiceTest.java
├── pom.xml
└── README.md
```

## ⚙️ Requirements

- JDK 17 or later
- Apache Maven 3.x
- Git

## 🚀 Running Automated Tests

Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/equipment-reservation-testing.git
```

Navigate to the project directory:

```bash
cd equipment-reservation-testing
```

Run all automated tests:

```bash
mvn clean test
```

## 📊 Code Coverage with JaCoCo

The project integrates JaCoCo to measure how much of the application code is executed during testing.

Generate the coverage report:

```bash
mvn clean test
```

Open the generated report:

```text
target/site/jacoco/index.html
```

The report provides information about:

- Instruction coverage.
- Branch coverage.
- Line coverage.
- Method coverage.
- Class coverage.

## 🔄 DevOps and Software Quality

This project introduces important practices related to software quality and DevOps:

- Automated test execution.
- Build automation using Maven.
- Continuous verification of application behavior.
- Code coverage monitoring.
- Early detection of software defects.

## 👨‍💻 Author

**Mohammed Amine Sidhoum**

Computer Science Engineering Student

---

⭐ If you find this project useful, feel free to star the repository!
