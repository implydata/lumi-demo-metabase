# Metabase for Lumi Demo

This component provides a pre-configured [Metabase](https://www.metabase.com/) instance with a **custom native Imply Lumi JDBC Driver plugin** (`io.imply.lumi.LumiDriver`), connecting directly to Lumi's SQL REST API (`/druid/v2/sql/`).

## Architecture

Metabase is containerized with a built-in driver plugin JAR located in `/plugins/lumi.metabase-driver.jar`.

- **Driver**: Native Java JDBC driver (`LumiDriver`) communicating directly with Imply Lumi's `/druid/v2/sql/` endpoint over HTTPS.
- **Provisioning**: A one-shot `metabase-init` sidecar container automatically configures the admin user, registers the database connection, creates saved questions, and builds a dashboard on initial boot.
- **Port**: Metabase runs on port `3001` (mapped from container `3000`).

## Dashboard

The pre-configured **Lumi Overview** dashboard includes 3 visualization cards powered by `iow_events`:
1. **Requests Over Time**: Line chart showing request volume per hour over the last 24 hours.
2. **Distinct Client IPs by Method**: Donut / pie chart showing distinct client IPs per HTTP method.
3. **Top Referrers**: Horizontal row chart showing top 10 referring websites.

## Credentials

- **URL**: `http://localhost:3001/dashboard/2`
- **Admin Email**: `admin@example.com`
- **Password**: `druid123!`

## Directory Structure

```
env/lumi-demo-metabase/
├── Dockerfile                  # Multi-stage Docker build compiling the Lumi driver JAR
├── docker-compose.yml          # Metabase and metabase-init services
├── setup-metabase.sh           # One-shot automated provisioning script
├── README.md                   # This documentation
└── driver/
    ├── metabase-plugin.yaml    # Metabase plugin manifest
    └── src/
        ├── io/imply/lumi/      # Java JDBC Driver implementation
        │   ├── LumiDriver.java
        │   ├── LumiConnection.java
        │   ├── LumiStatement.java
        │   ├── LumiPreparedStatement.java
        │   ├── LumiResultSet.java
        │   ├── LumiResultSetMetaData.java
        │   ├── LumiDatabaseMetaData.java
        │   └── SimpleJson.java
        └── metabase/driver/    # Metabase Clojure driver namespace
            └── lumi.clj
```
