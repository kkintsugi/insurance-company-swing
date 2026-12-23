# Insurance Company Management System

A desktop application for keeping records of an insurance company’s agents, clients and policies. Built with Java and Swing as a second-year OOP course project.

The user interface is in Ukrainian.

## Features

- Add, edit and delete agents, clients and insurance policies
- Six reports:
  1. List of clients
  2. Number of policies
  3. Most expensive policy
  4. Average policy cost
  5. Agents with the most unique clients (ties included)
  6. Most popular insurance types (ties included)
- Save and load data as a UTF-8 text file
- Input validation: name format, phone number, dates, cost
- Data protection:
  - duplicate phone numbers are rejected within each role
  - agents and clients with policies cannot be deleted
  - a broken file does not change the data already loaded
  - saving goes through a temporary file
  - a warning appears before unsaved changes are lost

## Tech stack

Java 25, Swing, Java Collections, NIO.2. No external dependencies.

## Project structure

```
src/
├── model/       Person (abstract), Agent, Client, Policy, InsurancePeriod, InsuranceType
├── controller/  InsuranceManager (collections and reports), DataStorage (file I/O)
└── gui/         Main, MainFrame, PersonPanel, PolicyPanel, RequestsPanel
files/           default folder for saved data
```

## How to run

Requires JDK 25.

**IntelliJ IDEA:** open the project, mark `src` as Sources Root and run `gui.Main`.

**Command line**, from the project root:

```
javac -d out src/model/*.java src/controller/*.java src/gui/*.java
java -cp out gui.Main
```

The application starts with sample data: three agents, three clients and three policies.

## File format

One record per line, fields separated by `;`:

```
AGENT;id;full name;phone
CLIENT;id;full name;phone
POLICY;id;type;insured event;cost;client id;agent id;start date;end date
```

## Possible improvements

- Unit tests (JUnit)
- Maven or Gradle build
- `BigDecimal` for money
- Database storage instead of a text file
