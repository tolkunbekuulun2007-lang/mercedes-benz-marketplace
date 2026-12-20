package edu.university.mercedes.account.web;

import edu.university.mercedes.account.domain.UserAccount;

import java.util.UUID;

public record AccountResponse(UUID id, String email, String displayName, String role) {
    public static AccountResponse from(UserAccount account) {
        return new AccountResponse(account.getId(), account.getEmail(), account.getDisplayName(), account.getRole());
    }
}
