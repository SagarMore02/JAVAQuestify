package com.questify.enums;

public enum Department {
    ComputerScience("Computer-Science"),
    ComputerApplications("Computer-Applications"),
    DataScience("Data-Science"),
    IMCA("IMCA"),
    NA("N/A");

    private final String value;

    Department(String value) { this.value = value; }

    public String getValue() { return value; }

    public static Department fromValue(String value) {
        for (Department d : values()) {
            if (d.value.equals(value)) return d;
        }
        throw new IllegalArgumentException("Unknown department: " + value);
    }
}
