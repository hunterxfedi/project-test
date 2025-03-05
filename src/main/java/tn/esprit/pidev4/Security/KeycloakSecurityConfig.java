package tn.esprit.pidev4.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class KeycloakSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for APIs
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/users/login").permitAll()
                        .requestMatchers("/api/users/forgot-password").permitAll()
                        .requestMatchers("/api/users/sso/login").permitAll()
                        .requestMatchers("/api/users").hasAuthority("ROLE_ADMINSYS")
                        .requestMatchers("/admin/**").hasAuthority("ROLE_realm-admin")
                        .requestMatchers("/user/**").hasAuthority("ROLE_realm-admin")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

        // Set the authority claim path for realm_access.roles
        grantedAuthoritiesConverter.setAuthoritiesClaimName("realm_access.roles");

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);

        // Custom conversion to handle both sets of roles from the JWT
        authenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // Log the JWT claims to check its content
            System.out.println("JWT Claims: " + jwt.getClaims());

            // Convert and collect authorities from realm_access
            Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(jwt);

            // Check if there are roles in resource_access
            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            if (resourceAccess != null) {
                // Iterate over resource_access to find any nested maps that contain roles
                for (Map.Entry<String, Object> entry : resourceAccess.entrySet()) {
                    Object value = entry.getValue();
                    if (value instanceof Map) {
                        // Here we expect the value to be a Map with roles
                        Map<String, Object> realmManagement = (Map<String, Object>) value;
                        if (realmManagement.containsKey("roles")) {
                            List<String> roles = (List<String>) realmManagement.get("roles");
                            if (roles != null) {
                                // Add roles from resource_access to authorities collection
                                roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
                            }
                        }
                    }
                }
            }

            // Extract and add roles from realm_access (direct claim)
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                List<String> roles = (List<String>) realmAccess.get("roles");
                roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
            }

            // Log the authorities for debugging purposes
            authorities.forEach(authority -> System.out.println("Authority: " + authority.getAuthority()));

            return authorities;
        });

        return authenticationConverter;
    }
}
