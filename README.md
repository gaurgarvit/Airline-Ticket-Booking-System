# Service Registry

This project is a Spring Boot based Eureka service registry for the AirFlee system. It acts as the central discovery server where other services can register themselves and discover each other.

## Stack

- Java 17
- Spring Boot 4.0.6
- Spring Cloud 2025.1.1
- Netflix Eureka Server
- Maven Wrapper

## Project Structure

```text
service-registry/
|-- src/
|   |-- main/
|   |   |-- java/com/airflee/serviceregistry/
|   |   `-- resources/
|   `-- test/
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
`-- README.md
```

## Configuration

The application is currently configured with:

- Application name: `service-registry`
- Port: `8761`
- Eureka client registration: disabled
- Eureka registry fetch: disabled

This is expected for a standalone Eureka server.

Main configuration lives in `src/main/resources/application.yml`.

## Run Locally

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
./mvnw spring-boot:run
```

Once started, the Eureka dashboard is available at:

```text
http://localhost:8761
```

## Build

```powershell
.\mvnw.cmd clean package
```

## Test

```powershell
.\mvnw.cmd test
```

## Main Class

The application entry point is:

`com.airflee.serviceregistry.ServiceRegistryApplication`

It is annotated with `@EnableEurekaServer`, which enables Eureka server functionality.

## Notes

- `application.properties` currently contains only the application name.
- `application.yml` contains the effective runtime configuration for the registry.
- Other microservices should be configured to register with this server using `http://localhost:8761/eureka/`.
