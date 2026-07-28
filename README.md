# Lab 4 API

This repository contains a Spring Boot web application built around the Chinook-style data model. It provides a REST-style API layer, server-rendered Thymeleaf pages, and user-management features such as registration, login, password changes, and admin user controls.

## What this project includes

- Spring Boot 4 web application with MVC and Thymeleaf views
- Responsive Bootstrap-based navigation for desktop and mobile layouts
- User authentication-related pages:
  - Login
  - Registration
  - Change password
  - User administration
- User management actions such as:
  - viewing users
  - changing roles
  - toggling enabled/disabled state
  - deleting users
- OpenAPI documentation through SpringDoc
- PostgreSQL database integration

## Project structure

- `src/main/java` - application code, controllers, services, repositories, and domain models
- `src/main/resources/templates` - Thymeleaf HTML templates
- `src/main/resources/static` - static assets such as CSS and the home page
- `src/main/resources/application.properties` - application configuration
- `src/test/java` - test classes for the application

## Prerequisites

- Java 21
- Maven
- A PostgreSQL database

## Running the application

From the project root, run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
./mvnw.cmd spring-boot:run
```

The application will start on port `8080` by default.

## Main routes

- `/` - home page
- `/login` - login page
- `/register` - registration page
- `/change-password` - password change page
- `/admin/users` - user administration page

## API documentation

Once the app is running, the Swagger UI is available at:

- `/swagger-ui/index.html`

## Testing

Run the test suite with:

```bash
./mvnw test
```

## Notes

The current configuration points to a PostgreSQL database defined in `src/main/resources/application.properties`. If you want to use a different database, update that file with your own connection settings.
