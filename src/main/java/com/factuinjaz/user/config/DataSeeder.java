package com.factuinjaz.user.config;

import com.factuinjaz.user.entity.Permission;
import com.factuinjaz.user.entity.Role;
import com.factuinjaz.user.repository.PermissionRepository;
import com.factuinjaz.user.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public DataSeeder(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Seed permissions
        Permission userRead = createPermissionIfNotExists("USER_READ");
        Permission userWrite = createPermissionIfNotExists("USER_WRITE");
        Permission userDelete = createPermissionIfNotExists("USER_DELETE");
        Permission roleManage = createPermissionIfNotExists("ROLE_MANAGE");

        // Seed roles
        createRoleIfNotExists("ROLE_USER", Set.of(userRead));
        createRoleIfNotExists("ROLE_MANAGER", Set.of(userRead, userWrite));
        createRoleIfNotExists("ROLE_ADMIN", Set.of(userRead, userWrite, userDelete, roleManage));
    }

    private Permission createPermissionIfNotExists(String name) {
        return permissionRepository.findByName(name)
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder().name(name).build()
                ));
    }

    private void createRoleIfNotExists(String name, Set<Permission> permissions) {
        if (!roleRepository.existsByName(name)) {
            roleRepository.save(
                    Role.builder().name(name).permissions(permissions).build()
            );
        }
    }
}
