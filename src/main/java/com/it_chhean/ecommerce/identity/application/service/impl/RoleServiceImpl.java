package com.it_chhean.ecommerce.identity.application.service.impl;

import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.identity.application.dto.request.RoleRequest;
import com.it_chhean.ecommerce.identity.application.dto.response.RoleResponse;
import com.it_chhean.ecommerce.identity.application.service.RoleService;
import com.it_chhean.ecommerce.identity.domain.model.Role;
import com.it_chhean.ecommerce.identity.domain.model.User;
import com.it_chhean.ecommerce.identity.domain.repository.RoleRepository;
import com.it_chhean.ecommerce.identity.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        if (roleRepository.isRoleAlreadyInUse(request.name())) {
            throw new IllegalArgumentException("A role name is already used.");
        }

        Role role = Role.create(request.name());

        return roleRepository.save(role);
    }

    @Override
    public RoleResponse getRoleById(Integer id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role with ID " + id + " not found"));
        return new RoleResponse(role.getId(), role.getName());
    }

    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with name: " + name));
    }

    @Override
    public List<RoleResponse> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        return roles.stream()
                .map(role -> new RoleResponse(role.getId(), role.getName()))
                .toList();
    }

    @Override
    @Transactional
    public void deleteRole(Integer id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete. Role not found with ID: " + id);
        }
        roleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void assignRoleToUser(Long userId, String roleName) {
        User user = findUserById(userId);
        Role role = findByName(roleName);

        if (user.getRoles().contains(role)) {
            throw new IllegalArgumentException("User already has this role assigned.");
        }

        user.assignRole(role);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void removeRoleFromUser(Long userId, String roleName) {
        User user = findUserById(userId);
        Role role = findByName(roleName);

        if (!user.getRoles().contains(role)) {
            throw new ResourceNotFoundException("User does not have this role assigned.");
        }

        user.removeRole(role);
        userRepository.save(user);
    }

    @Override
    public Set<RoleResponse> getRolesByUserId(Long userId) {
        return findUserById(userId).getRoles().stream()
                .map(RoleResponse::from)
                .collect(Collectors.toSet());
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id)
        );
    }
}