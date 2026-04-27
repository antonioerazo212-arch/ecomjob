package org.ecomjob.userservice.service;

import lombok.AllArgsConstructor;
import org.ecomjob.userservice.model.Role;
import org.ecomjob.userservice.model.RoleName;
import org.ecomjob.userservice.model.User;
import org.ecomjob.userservice.repository.RoleRepository;
import org.ecomjob.userservice.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {


    private UserRepository userRepository;
    private RoleRepository roleRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .toList();
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), authorities);
    }

    public User save(User user) {
        Set<Role> managedRoles = new HashSet<>();
        for (Role role : user.getRoles()) {
            RoleName roleName = role.getName();
            if (roleName == null) {

                throw new IllegalArgumentException("Each role must include a valid name");
            }
            Role managedRole = roleRepository.findByName(roleName)
                    .orElseGet(() -> roleRepository.save(new Role(roleName)));
            managedRoles.add(managedRole);
        }
        user.setRoles(managedRoles);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
}
