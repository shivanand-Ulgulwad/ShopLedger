
package com.shopledger.auth.security;

import com.shopledger.auth.service.JwtService;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.user.entity.UserEntity;
import com.shopledger.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.extractClaims(token);

            Long userId = Long.valueOf(claims.getSubject());

            Optional<UserEntity> optionalUser =
                    userRepository.findWithShopById(userId);

            if (optionalUser.isPresent()) {
                UserEntity user = optionalUser.get();
                ShopEntity shop = user.getShop();

                boolean userIsActive = user.isActive();
                boolean shopIsActive = shop != null && shop.isActive();

                boolean shopCodeMatches =
                        shop != null
                                && shop.getShopCode().equalsIgnoreCase(
                                claims.get("shopCode", String.class)
                        );

                if (userIsActive && shopIsActive && shopCodeMatches) {
                    authenticateUser(user);
                }
            }

        } catch (JwtException | IllegalArgumentException exception) {
            // Invalid, expired, or malformed tokens are not authenticated.
        }

        filterChain.doFilter(request, response);
    }

    private void authenticateUser(UserEntity user) {

        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(authority)
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }
}
