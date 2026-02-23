package com.ticket.app.config.security;

import com.ticket.app.modules.user.model.UserEntity;
import com.ticket.app.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        UserEntity user = this.userRepository.findByEmailWithOrganizer(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado. "));

        return new CustomUserDetails(user);

    }

    public CustomUserDetails loadUserById(Long id) {
        UserEntity user = this.userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado. "));

        return new CustomUserDetails(user);
    }
}
