package com.example.ejb;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/ejb-api")
public class RestApplication extends Application {
    // No implementation needed; this enables JAX-RS
}
