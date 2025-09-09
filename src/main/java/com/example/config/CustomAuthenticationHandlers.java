package com.example.config;

import com.example.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationHandlers {

    @Component
    public static class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
        
        private final UserRepository userRepository;

        public CustomAuthenticationSuccessHandler(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                            Authentication authentication) throws IOException, ServletException {
            userRepository.findByEmail(authentication.getName()).ifPresent(user -> {
                user.resetFailedAttempts();
                userRepository.save(user);
            });
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"message\":\"Login successful\"}");
            response.setContentType("application/json");
        }
    }

    @Component
    public static class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {
        
        private final UserRepository userRepository;

        public CustomAuthenticationFailureHandler(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        @Override
        public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                            AuthenticationException exception) throws IOException, ServletException {
            String username = request.getParameter("username");
            if (username != null) {
                userRepository.findByEmail(username).ifPresent(user -> {
                    user.incrementFailedAttempts();
                    userRepository.save(user);
                });
            }
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Authentication failed: " + exception.getMessage() + "\"}");
            response.setContentType("application/json");
        }
    }
}