package com.joaquin_roldan.trainup_v2.filters;

import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserService userService;
    private final TokenService tokenService;
    private final String cookieName;
    private final HandlerExceptionResolver resolver;

    public JwtAuthenticationFilter(UserService userService,
                                   TokenService tokenService,
                                   @Value("${application.security.cookie.name}") String cookieName,
                                   @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.cookieName = cookieName;
        this.resolver = resolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        List<String> publicPaths = List.of(
                "/auth/register",
                "/auth/login",
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/swagger-resources/**",
                "/webjars/**"
        );
        return publicPaths.contains(path);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) {
        try {
            String token = extractToken(request);

            if(token == null || !tokenService.validateToken(token)){
                filterChain.doFilter(request, response);
                return;
            }

            String email = tokenService.extractEmail(token);

            if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                UserDetails userDetails = userService.loadUserByUsername(email);

                if (tokenService.isTokenValid(token, userDetails)){
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            filterChain.doFilter(request,response);
        } catch (Exception e) {
            resolver.resolveException(request, response, null, e);
        }
    }

    private String extractToken(@NonNull HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies==null) return null;

        for(Cookie cookie : cookies){
            if (cookie.getName().equals(cookieName)){
                return cookie.getValue();
            }
        }
        return null;
    }
}
