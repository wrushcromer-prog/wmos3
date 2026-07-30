# WMOS — Warehouse Management Operating System

WMOS is a lightweight warehouse management application: it tracks ship-to customers, their inbound
and outbound shipments, the tasks performed against each shipment (wave release, pick, pack, load),
and the warehouse operators who work them, along with their certifications.

It is a Spring Boot / Thymeleaf web application built with Maven or Gradle.

## Functional overview

| Screen | Route | Purpose |
|--------|-------|---------|
| Operations dashboard | `/` | Landing screen |
| Find customers | `/customers/find` | Search ship-to customers by name |
| Customer list | `/customers` | Paged customer list with their shipments |
| Customer detail | `/customers/{id}` | Customer address/contact plus shipments and tasks |
| New / edit shipment | `/customers/{id}/shipments/new` | Shipment number, ship date, shipment type |
| Add task | `/customers/{id}/shipments/{shipmentId}/tasks/new` | Log a task against a shipment |
| Warehouse operators | `/operators.html` | Operator roster with skills |

Domain model:

- `Customer` — ship-to party (contact name, address, city, telephone) with many `Shipment`s
- `Shipment` — shipment number, ship date and a `ShipmentType` (outbound, inbound, return,
  transfer, replenishment, crossdock), with many `Task`s
- `Task` — dated activity against a shipment (wave released, picked, packed, loaded on trailer)
- `Operator` — warehouse operator with `Skill`s (forklift, hazmat, cycle count)

## Run WMOS locally

Java 17 or later is required for the build, and the application can run with Java 17 or newer.

```bash
git clone https://github.com/wrushcromer-prog/wmos3.git
cd wmos3
./mvnw spring-boot:run
```

With Gradle, the command is as follows:

```bash
./gradlew bootRun
```

You can then access WMOS at <http://localhost:8080/>.

## Building a Container

There is no `Dockerfile` in this project. You can build a container image (if you have a docker
daemon) using the Spring Boot build plugin:

```bash
./mvnw spring-boot:build-image
docker images | grep wmos
docker run -p 8080:8080 docker.io/library/manhattan-wmos:latest
```

## Database configuration

In its default configuration, WMOS uses an in-memory database (H2) which
gets populated at startup with data. The h2 console is exposed at `http://localhost:8080/h2-console`,
and it is possible to inspect the content of the database using the `jdbc:h2:mem:<uuid>` URL. The UUID is printed at startup to the console.

A similar setup is provided for MySQL and PostgreSQL if a persistent database configuration is needed. Note that whenever the database type changes, the app needs to run with a different profile: `spring.profiles.active=mysql` for MySQL or `spring.profiles.active=postgres` for PostgreSQL. See the [Spring Boot documentation](https://docs.spring.io/spring-boot/how-to/properties-and-configuration.html#howto.properties-and-configuration.set-active-spring-profiles) for more detail on how to set the active profile.

You can start MySQL or PostgreSQL locally with whatever installer works for your OS or use docker:

```bash
docker run -e MYSQL_USER=wmos -e MYSQL_PASSWORD=wmos -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=wmos -p 3306:3306 mysql:9.7
```

or

```bash
docker run -e POSTGRES_USER=wmos -e POSTGRES_PASSWORD=wmos -e POSTGRES_DB=wmos -p 5432:5432 postgres:18.4
```

Further documentation is provided for [MySQL](src/main/resources/db/mysql/wmos_db_setup_mysql.txt)
and [PostgreSQL](src/main/resources/db/postgres/wmos_db_setup_postgres.txt).

Instead of vanilla `docker` you can also use the provided `docker-compose.yml` file to start the database containers. Each one has a service named after the Spring profile:

```bash
docker compose up mysql
```

or

```bash
docker compose up postgres
```

## Test Applications

At development time we recommend you use the test applications set up as `main()` methods in `WmosIntegrationTests` (using the default H2 database and also adding Spring Boot Devtools), `MySqlTestApplication` and `PostgresIntegrationTests`. These are set up so that you can run the apps in your IDE to get fast feedback and also run the same classes as integration tests against the respective database. The MySql integration tests use Testcontainers to start the database in a Docker container, and the Postgres tests use Docker Compose to do the same thing.

## Compiling the CSS

There is a `wmos.css` in `src/main/resources/static/resources/css`. It was generated from the `wmos.scss` source, combined with the [Bootstrap](https://getbootstrap.com/) library. If you make changes to the `scss`, or upgrade Bootstrap, you will need to re-compile the CSS resources using the Maven profile "css", i.e. `./mvnw package -P css`. There is no build profile for Gradle to compile the CSS.

## Working with WMOS in your IDE

### Prerequisites

The following items should be installed in your system:

- Java 17 or newer (full JDK, not a JRE)
- [Git command line tool](https://help.github.com/articles/set-up-git)
- Your preferred IDE
  - Eclipse with the m2e plugin. Note: when m2e is available, there is a m2 icon in `Help -> About` dialog. If m2e is
  not there, follow the installation process [here](https://www.eclipse.org/m2e/)
  - [Spring Tools Suite](https://spring.io/tools) (STS)
  - [IntelliJ IDEA](https://www.jetbrains.com/idea/)
  - [VS Code](https://code.visualstudio.com)

### Steps

1. Inside Eclipse or STS:

    Open the project via `File -> Import -> Maven -> Existing Maven project`, then select the root directory of the cloned repo.

    Then either build on the command line `./mvnw generate-resources` or use the Eclipse launcher (right-click on project and `Run As -> Maven install`) to generate the CSS. Run the application's main method by right-clicking on it and choosing `Run As -> Java Application`.

1. Inside IntelliJ IDEA:

    In the main menu, choose `File -> Open` and select the WMOS [pom.xml](pom.xml). Click on the `Open` button.

    - CSS files are generated from the Maven build. You can build them on the command line `./mvnw generate-resources` or right-click on the `manhattan-wmos` project then `Maven -> Generates sources and Update Folders`.

    - A run configuration named `WmosApplication` should have been created for you if you're using a recent Ultimate version. Otherwise, run the application by right-clicking on the `WmosApplication` main class and choosing `Run 'WmosApplication'`.

1. Navigate to WMOS at [http://localhost:8080](http://localhost:8080) in your browser.

## Looking for something in particular?

| Spring Boot Configuration | Class or Java property files |
|---------------------------|-----------------------------|
| The Main Class | [WmosApplication](src/main/java/com/manhattan/wmos/WmosApplication.java) |
| Properties Files | [application.properties](src/main/resources) |
| Caching | [CacheConfiguration](src/main/java/com/manhattan/wmos/system/CacheConfiguration.java) |

## Credits

This application is derived from the [Spring PetClinic](https://github.com/spring-projects/spring-petclinic)
sample application, re-skinned as a warehouse management system.

## License

Released under version 2.0 of the [Apache License](https://www.apache.org/licenses/LICENSE-2.0).
