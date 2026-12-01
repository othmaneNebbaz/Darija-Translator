package com.darija.translator.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Jakarta RESTful Web Services application entry point.
 * Exposes all REST resources under the {@code /api} base path.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
