
package com.fitcore.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (!userAccountRepository.existsByUsername("admin")) {

            String password = System.getenv("FITCORE_ADMIN_PASSWORD");

            if (password == null || password.isBlank()) {
                System.out.println(
                        "Admin account not created: password environment variable missing."
                );
                return;
            }

            UserAccount admin = new UserAccount();

            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole("ADMIN");
            admin.setEnabled(true);
            admin.setTrainer(null);

            userAccountRepository.save(admin);

            System.out.println(
                    "FitCore admin account created successfully!"
            );
        }
    }
}
