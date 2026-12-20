package edu.university.mercedes.account.application;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository; this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount register(String email, String displayName, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(normalizedEmail)) throw new DuplicateAccountException();
        return repository.save(new UserAccount(normalizedEmail, displayName.trim(), passwordEncoder.encode(rawPassword)));
    }
}
