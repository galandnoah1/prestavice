package com.galandnoah.prestavice.seeder;

import com.galandnoah.prestavice.auth.entity.Role;
import com.galandnoah.prestavice.auth.entity.UserRole;
import com.galandnoah.prestavice.auth.repository.RoleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoleSeeder implements ApplicationRunner {
    private final RoleRepository roleRepository;


    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {

        for (UserRole role: UserRole.values())
        {
            if (roleRepository.findByName(role).isEmpty())
            {
                roleRepository.save(new Role(role));
                log.info("Role {} has been created", role);
            }
        }
    }
}
