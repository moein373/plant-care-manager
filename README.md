
# Plant Care Manager

[![Build Status](https://github.com/moein373/plant-care-manager/actions/workflows/maven.yml/badge.svg?branch=master)](https://github.com/moein373/plant-care-manager/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/moein373/plant-care-manager/badge.svg?branch=master)](https://coveralls.io/github/moein373/plant-care-manager?branch=master)

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=alert_status)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=coverage)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=sqale_index)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=bugs)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=vulnerabilities)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=code_smells)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)
[![Duplicated Lines](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager&metric=duplicated_lines_density)](https://sonarcloud.io/dashboard?id=moein373_plant-care-manager)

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

## Application packaging and execution

The executable JAR is created by the Maven Assembly Plugin during
the package phase.

To build the application:

    mvn clean package

The generated executable JAR is located in the target directory:

    target/plant-care-manager-0.0.1-SNAPSHOT-jar-with-dependencies.jar

It contains the application classes and runtime dependencies.
Test dependencies are not included.

The application can be executed independently of Eclipse and Maven.
To display the available command-line options:

    java -jar target/plant-care-manager-0.0.1-SNAPSHOT-jar-with-dependencies.jar --help

A running MongoDB instance is required to use the application.
For local execution, MongoDB can be started using Docker:

    docker run -d --name plantcare-mongo -p 127.0.0.1:27018:27017 mongo:4.4.3

The application can then be started with the following command:

    java -jar target/plant-care-manager-0.0.1-SNAPSHOT-jar-with-dependencies.jar --mongo-host localhost --mongo-port 27018 --db-name plantcare --db-collection plant

The database connection can be configured through these options:

| Option | Default value |
| --- | --- |
| --mongo-host | localhost |
| --mongo-port | 27017 |
| --db-name | plantcare |
| --db-collection | plant |

After closing the application, the MongoDB container can be stopped:

    docker stop plantcare-mongo

The Maven Exec Plugin checks that the generated JAR can be executed
during the verify phase. The help option is used so that the graphical
interface does not remain open during the automated build.

## Coverage

Code coverage is measured using JaCoCo, with a required line and branch
coverage of 100% for the included classes.

The application entry point is excluded from coverage measurement
because it is responsible for application initialization and is tested
through the end-to-end tests.

Mutation testing is performed using PIT and focuses on the model,
repository and controller classes. All 35 generated mutations are killed.

Coverage reports are published to Coveralls through GitHub Actions.

## Code quality

Code quality is checked using SonarCloud as part of the CI workflow.
The analysis includes both production and test code and uses the
coverage reports generated by JaCoCo.

The project has no open issues, no technical debt and no duplicated
code. Coverage is 100% within the configured scope.

GitHub Actions dependencies are pinned to full commit hashes.

## Continuous integration

The GitHub Actions workflow runs the Maven build on pushes and pull
requests using Java 17. It executes all three test suites, checks the
coverage and mutation thresholds, and uploads the coverage report.

SonarCloud analysis is performed on the master branch and internal
pull requests targeting master.

## Author

Moein Moradi
