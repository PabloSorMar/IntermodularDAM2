package com.vulnfollowup.security;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email, String nombreCompleto, String rol) {}
