package com.house.services;

import com.common_lib.utils.constants.Role;
import com.house.entity.UserEntity;
import com.house.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        OAuth2User oAuth2User = super.loadUser(userRequest);
        String provider = userRequest.getClientRegistration().getRegistrationId();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }
        UserEntity byEmail = userRepository.findByEmail(email);
        if (byEmail == null)
        {
            UserEntity user = UserEntity.builder()
                    .email(email)
                    .name(name)
                    .password(passwordEncoder.encode("oauth2_user"))
                    .role(Role.USER)
                    .createdAt(LocalDateTime.now())
                    .build();
            return (OAuth2User) userRepository.save(user);
        }

        return oAuth2User;
    }
}