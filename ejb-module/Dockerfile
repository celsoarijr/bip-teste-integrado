FROM gradle:8.5-jdk17 AS build
WORKDIR /app
COPY build.gradle settings.gradle ./
COPY src ./src
RUN gradle clean build -x test --no-daemon

FROM quay.io/wildfly/wildfly:30.0.0.Final-jdk17

USER root

# 1. Download Postgres Driver
RUN curl -L -o /tmp/postgresql.jar https://jdbc.postgresql.org/download/postgresql-42.7.2.jar

# 2. Configure WildFly (Driver + Datasource)
# We use a CLI script to add the module and driver.
# CRITICAL FIXES:
# - Removed 'jakarta.api' from dependencies (it does not exist).
# - Added Datasource with a DUMMY connection-url to pass build-time validation.
# - Used 'sed' to replace the dummy URL with the ${env.VAR} expression for runtime.

RUN echo "embed-server --std-out=echo" > /tmp/setup.cli && \
    echo "module add --name=org.postgresql --resources=/tmp/postgresql.jar --dependencies=jakarta.transaction.api" >> /tmp/setup.cli && \
    echo "/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver)" >> /tmp/setup.cli && \
    echo "/subsystem=datasources/data-source=PostgresDS:add(jndi-name=java:jboss/datasources/PostgresDS,driver-name=postgresql,connection-url=jdbc:postgresql://localhost:5432/dummy,user-name=\${env.DB_USER},password=\${env.DB_PASS},valid-connection-checker-class-name=org.jboss.jca.adapters.jdbc.extensions.postgres.PostgreSQLValidConnectionChecker,exception-sorter-class-name=org.jboss.jca.adapters.jdbc.extensions.postgres.PostgreSQLExceptionSorter)" >> /tmp/setup.cli && \
    echo "stop-embedded-server" >> /tmp/setup.cli && \
    /opt/jboss/wildfly/bin/jboss-cli.sh --file=/tmp/setup.cli && \
    rm /tmp/setup.cli && \
    # Replace the dummy URL with the actual environment variable expression in standalone.xml
    sed -i 's|jdbc:postgresql://localhost:5432/dummy|jdbc:postgresql://${env.DB_HOST}:${env.DB_PORT}/${env.POSTGRES_DB}|g' /opt/jboss/wildfly/standalone/configuration/standalone.xml

# 3. Deploy Application
COPY --from=build /app/build/libs/*.war /opt/jboss/wildfly/standalone/deployments/

# 4. Expose Ports
EXPOSE 8080 9990

# Create a management user
RUN /opt/jboss/wildfly/bin/add-user.sh -u admin -p Admin#123 --silent

# 5. Set Entrypoint
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]