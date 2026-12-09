package com.it_chhean.ecommerce.identity.infrastructure.config;

import com.it_chhean.ecommerce.identity.domain.model.Role;
import com.it_chhean.ecommerce.identity.domain.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ensures the roles required by the application exist on startup.
 */
@Component
public class DefaultRoleInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DefaultRoleInitializer.class);
    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final RoleRepository roleRepository;

    public DefaultRoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (roleRepository.isRoleAlreadyInUse(DEFAULT_ROLE)) {
            return;
        }

        roleRepository.save(Role.create(DEFAULT_ROLE));
        log.info("Created default role {}", DEFAULT_ROLE);
    }
}
