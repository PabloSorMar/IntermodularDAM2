package com.vulnfollowup.security;

import java.util.Optional;

public interface TokenVerifier {

  Optional<AuthenticatedUser> verify(String bearerToken);
}
