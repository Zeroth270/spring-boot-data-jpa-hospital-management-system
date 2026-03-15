package com.codingshuttle.youtube.hospitalManagement.Security;

import com.codingshuttle.youtube.hospitalManagement.dto.LoginRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.LoginResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.SignUpResponseDto;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthUtil authUtil;

    public LoginResponseDto login(LoginRequestDto requestDto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requestDto.getUserName(), requestDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();

        String token = authUtil.generateAccessToken(user);

        return new LoginResponseDto(token, user.getId());

    }

    public SignUpResponseDto signup(LoginRequestDto signUpDto) throws IllegalAccessException {

        User user = userRepository.findByUsername(signUpDto.getUserName()).orElse(null);

        if (user != null) {
            throw new IllegalAccessException("User Already Exists");
        }

        user = userRepository.save(
                User.builder()
                        .username(signUpDto.getUserName())
                        .password(passwordEncoder.encode(signUpDto.getPassword()))
                        .build()
        );

        return new SignUpResponseDto(user.getId(), user.getUsername());
    }
}
