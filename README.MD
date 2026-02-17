# Network Deployment Application

## Startup

### Prerequisites

Ensure the following software is installed:

- Docker
- Java 21 or later
- Bash

### Running the Application

From the project root directory, execute:

```sh
sh run.sh
```

The script performs the following steps:
- Builds the application using the included Gradle wrapper.
- Builds a Docker image based on the provided Dockerfile.
- Starts the services using Docker Compose, including:  
The application container  
A PostgreSQL database instance  

Default database credentials are defined in the docker-compose configuration and can be modified as needed.

After startup:
The application is available on port 8080.
PostgreSQL is exposed on port 5432.

### Test Data
The SQL script ```insert_data.sql``` is located in the project root directory.
It is not executed automatically as part of the startup process.
