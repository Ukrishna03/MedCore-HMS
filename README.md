MedCore HMS

A backend for managing a hospital, built with Java, Spring Boot and PostgreSQL.

It is a REST API that handles hospitals, departments, doctors, staff, patients, appointments, medical records, prescriptions and billing. Users log in with a JWT, and what they can do depends on their role.

What it does

Register and log in (passwords are hashed with BCrypt)

Manage hospitals, departments, doctors, staff and patients

Book and update appointments

Keep medical records

Create, view and delete prescriptions

Create invoices and mark them as paid

There are nine roles: SUPER_ADMIN, HOSPITAL_ADMIN, DOCTOR, NURSE, RECEPTIONIST, LAB_TECHNICIAN, PHARMACIST, ACCOUNTANT and PATIENT.

Built with

Java 17 and Spring Boot 4.2.0

Spring Security with JWT (JJWT 0.12.6)

Spring Data JPA and Hibernate

PostgreSQL, with Flyway for migrations

Maven

JUnit 5 and Mockito for tests

Postman for API testing

Running it locally

You need Java 17 or later, Maven, Git and PostgreSQL (I list 18, but a compatible version should work).

Clone the project:

bash

git clone https://github.com/Ukrishna03/MedCore-HMS.git

cd MedCore-HMS

Create the database:

sql

CREATE DATABASE medcore_hms;

Set DB_URL, DB_USERNAME and DB_PASSWORD as environment variables. src/main/resources/application.properties reads them like this:

properties

spring.datasource.url=${DB_URL}

spring.datasource.username=${DB_USERNAME}

spring.datasource.password=${DB_PASSWORD}

Set the JWT secret too, and don't commit it or your database password.

Build, test and run:

bash

mvn clean install

mvn test

mvn spring-boot:run

The app starts at http://localhost:8080. Flyway sets up the tables on startup (currently V1 to V12). To change the schema, add a new migration instead of editing an old one.

API

To register a patient, send POST /api/auth/register. To log in and get a token, send POST /api/auth/login. Protected endpoints need that token.

Module	Base path	Operations

Hospitals	/api/hospitals	create, list, view, update, delete

Patients	/api/patients	create, list, view, update, delete

Departments	/api/departments	create, list, view, update, delete

Doctors	/api/doctors	create, list, view, update, delete

Staff	/api/staff	create, list, view, update, delete

Appointments	/api/appointments	create, list, view, update, delete

Medical records	/api/medical-records	create, list, view, update, delete

Prescriptions	/api/prescriptions	create, list, view, delete

Billing	/api/billing	create, list, view, pay

View, update and delete take an ID, for example GET /api/patients/{id}. Paying an invoice is PATCH /api/billing/{id}/pay. Some list endpoints also need query parameters such as hospitalId or patientId, so check the controllers.

Project layout

Code lives under com.medcore.hms, split by feature (hospital, user, patient, doctor, billing and so on). Shared pieces are in security, config and exception.

Testing

I tested the API with Postman, including the main operations, prescription creation, invoice payment and the error cases: bad input (400), missing or invalid login (401), wrong role (403) and missing records (404).

What's next

Swagger / OpenAPI docs

Automated integration tests

Better user management for admins

Linking patient records to user accounts, so patients can use it themselves

Deployment and monitoring

Author

J. Uday Krishna, Java backend developer

https://github.com/Ukrishna03