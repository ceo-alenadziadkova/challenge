package com.alena.hotelsearch;

import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.oracle.OracleContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

public final class SharedContainers {

    private static final String ORACLE_IMAGE = "gvenzl/oracle-free:23-slim-faststart";
    private static final String KAFKA_IMAGE = "apache/kafka:4.4.0";
    private static final Duration ORACLE_STARTUP_TIMEOUT = Duration.ofMinutes(4);

    public static final OracleContainer ORACLE = new OracleContainer(
            DockerImageName.parse(ORACLE_IMAGE)
    ).withStartupTimeout(ORACLE_STARTUP_TIMEOUT);

    public static final KafkaContainer KAFKA = new KafkaContainer(
            DockerImageName.parse(KAFKA_IMAGE)
    );

    static {
        ORACLE.start();
        KAFKA.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            KAFKA.stop();
            ORACLE.stop();
        }));
    }

    private SharedContainers() {
    }
}
