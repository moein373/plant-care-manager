
# Plant Care Manager

[![Build Status](https://github.com/moein373/plant-care-manager/actions/workflows/maven.yml/badge.svg?branch=master)](https://github.com/moein373/plant-care-manager/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/moein373/plant-care-manager/badge.svg?branch=master)](https://coveralls.io/github/moein373/plant-care-manager?branch=master)

Plant Care Manager is a desktop application developed in Java as part
of a university project on testing, build automation and continuous
integration.

The application allows users to register plants, specify their location,
watering interval and last watering date, and remove plants from the
collection. Plant records are stored in MongoDB.

The graphical interface is implemented using Java Swing and follows
the Model-View-Controller pattern.

## Requirements

- Java 17
- Maven
- Docker

## Build and tests

To build the project and run all tests:

    mvn clean verify -Pjacoco,mutation-testing

Docker must be running before executing the build.
The MongoDB containers required by the tests are managed automatically
by Testcontainers.

The tests are organized into three separate source folders:

| Source folder | Test type | Number of tests |
| --- | --- | ---: |
| src/test/java | Unit | 57 |
| src/it/java | Integration | 14 |
| src/e2e/java | End-to-end | 5 |

Unit tests are executed by Maven Surefire, while integration and
end-to-end tests are executed separately by Maven Failsafe.

The end-to-end tests launch the application through its main method
using AssertJ Swing without directly accessing its internal classes.

## Coverage

Code coverage is measured using JaCoCo, with a required line and branch
coverage of 100% for the included classes.

The application entry point is excluded from coverage measurement
because it is responsible for application initialization and is tested
through the end-to-end tests.

Mutation testing is performed using PIT and focuses on the model,
repository and controller classes. All 35 generated mutations are killed.

Coverage reports are published to Coveralls through GitHub Actions.

## Continuous integration

The GitHub Actions workflow runs the Maven build on pushes and pull
requests using Java 17. It executes all three test suites, checks the
coverage and mutation thresholds, and uploads the coverage report.

## Author

Moein Moradi
