package com.barberapp.model;

public enum Rol {
    CLIENTE("Cliente"),
    BARBERO("Barbero");

    private final String displayName;

    Rol(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}