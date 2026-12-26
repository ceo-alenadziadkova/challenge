package com.alena.hotelsearch;

import org.testcontainers.oracle.OracleContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

public final class SharedContainers {

    private static final String ORACLE_IMAGE = "gvenzl/oracle-free:23-slim-faststart";
    private static final Duration ORACLE_STARTUP_TIMEOUT = Duration.ofMinutes(4);

    public static final OracleContainer ORACLE = new OracleContainer(
            DockerImageName.parse(ORACLE_IMAGE)
    ).withStartupTimeout(ORACLE_STARTUP_TIMEOUT);

    static {
        ORACLE.start();
        Runtime.getRuntime().addShutdownHook(new Thread(ORACLE::stop));
    }

    private SharedContainers() {
    }
}
