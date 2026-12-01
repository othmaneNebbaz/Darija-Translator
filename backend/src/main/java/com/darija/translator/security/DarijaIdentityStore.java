package com.darija.translator.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;

import java.util.Set;

/**
 * In-memory Jakarta Security {@link IdentityStore} validating Basic Auth credentials.
 */
@ApplicationScoped
public class DarijaIdentityStore implements IdentityStore {

    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "darija123";
    public static final String ROLE_USER = "USER";

    @Override
    public CredentialValidationResult validate(Credential credential) {
        if (credential instanceof UsernamePasswordCredential userPass) {
            String username = userPass.getCaller();
            String password = userPass.getPasswordAsString();
            if (DEFAULT_USERNAME.equals(username) && DEFAULT_PASSWORD.equals(password)) {
                return new CredentialValidationResult(username, Set.of(ROLE_USER));
            }
        }
        return CredentialValidationResult.INVALID_RESULT;
    }
}
