# Java Code Assignment

This is a short code assignment that explores various aspects of software development, including API implementation, documentation, persistence layer handling, and testing.

## About the assignment

You will find the tasks of this assignment on [CODE_ASSIGNMENT](CODE_ASSIGNMENT.md) file

## About the code base

This is based on https://github.com/quarkusio/quarkus-quickstarts

### Requirements

To compile and run this demo you will need:

- JDK 17+

In addition, you will need either a PostgreSQL database, or Docker to run one.

### Configuring JDK 17+

Make sure that `JAVA_HOME` environment variables has been set, and that a JDK 17+ `java` command is on the path.

## Building the demo

Execute the Maven build on the root of the project:

```sh
./mvnw package
```

## Running the demo

### Development with Docker Compose

Start the PostgreSQL database and Quarkus in dev mode:

```sh
docker compose --profile dev up app-dev
```

The application is available at <http://localhost:8081>. The `dev` profile uses the
PostgreSQL container at `db:5432` and recreates the schema with the sample data on startup.
The JVM debugger listens on `localhost:5005` (JDWP, no startup suspension); configure your IDE
to attach to that host and port. The production-style `app` service exposes its debugger on
`localhost:5006`. Both debug ports are bound to loopback only.
For local development outside Docker, start the database with `docker compose up -d db` and
run `bash ./mvnw quarkus:dev`; the `%dev` datasource connects to `localhost:15432`.

### Product fulfillment assignments

Associate a warehouse with a product for a store using:

```text
POST /store/{storeId}/products/{productId}/warehouses/{warehouseId}
GET  /store/{storeId}/products/{productId}/warehouses
DELETE /store/{storeId}/products/{productId}/warehouses/{warehouseId}
```

Assignments enforce a maximum of two warehouses per product and store, three distinct
warehouses per store, and five distinct product types per warehouse. Attempts to exceed a
limit return `409 Conflict`.

### Live coding with Quarkus

The Maven Quarkus plugin provides a development mode that supports
live coding. To try this out:

```sh
./mvnw quarkus:dev
```

In this mode you can make changes to the code and have the changes immediately applied, by just refreshing your browser.

    Hot reload works even when modifying your JPA entities.
    Try it! Even the database schema will be updated on the fly.

## (Optional) Run Quarkus in JVM mode

When you're done iterating in developer mode, you can run the application as a conventional jar file.

First compile it:

```sh
./mvnw package
```

Next we need to make sure you have a PostgreSQL instance running (Quarkus automatically starts one for dev and test mode). To set up a PostgreSQL database with Docker:

```sh
docker run -it --rm=true --name quarkus_test -e POSTGRES_USER=quarkus_test -e POSTGRES_PASSWORD=quarkus_test -e POSTGRES_DB=quarkus_test -p 15432:5432 postgres:13.3
```

Connection properties for the Agroal datasource are defined in the standard Quarkus configuration file,
`src/main/resources/application.properties`.

Then run it:

```sh
java -jar ./target/quarkus-app/quarkus-run.jar
```
    Have a look at how fast it boots.
    Or measure total native memory consumption...


## See the demo in your browser

Navigate to:

<http://localhost:8080/index.html>

Have fun, and join the team of contributors!

## Troubleshooting

Using **IntelliJ**, in case the generated code is not recognized and you have compilation failures, you may need to add `target/.../jaxrs` folder as "generated sources".