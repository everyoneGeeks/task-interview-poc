package com.poc.taskpoc.config;

public final class JbpmConfig {

    private JbpmConfig() {
    }

    public static final String GROUP_ID = "com.task";

    public static final String ARTIFACT_ID = "interview-poc-app";

    public static final String VERSION = "1.0.0";
    public static final String DEPLOYMENT_ID = GROUP_ID + ":" + ARTIFACT_ID + ":" + VERSION;

    public static final String PROCESS_ID = "interview-poc-app";
}