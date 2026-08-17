# Multi-stage Docker build for Metabase with custom Imply Lumi driver plugin

# Stage 1: Compile the Java JDBC driver and package into Metabase plugin JAR
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

COPY driver/src /build/src
COPY driver/metabase-plugin.yaml /build/metabase-plugin.yaml

RUN mkdir -p /build/classes && \
    javac -d /build/classes $(find /build/src/io -name "*.java") && \
    cp -r /build/src/metabase /build/classes/ && \
    cp /build/metabase-plugin.yaml /build/classes/metabase-plugin.yaml && \
    jar cvf /build/lumi.metabase-driver.jar -C /build/classes .

# Stage 2: Official Metabase image with custom driver in /plugins
FROM metabase/metabase:latest

COPY --from=builder /build/lumi.metabase-driver.jar /plugins/lumi.metabase-driver.jar
