package tn.esprit.pidev4.Security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.stream.Collectors;

public class CustomJwtGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Extract roles from the JWT
        Collection<String> roles = jwt.getClaimAsStringList("resource_access.realm-management.roles");

        // Log the roles
        System.out.println("Roles from JWT: ");
        roles.forEach(role -> System.out.println(role));

        // Convert to GrantedAuthority (Spring Security's authority model)
        return roles.stream()
                .map(role -> (GrantedAuthority) () -> "ROLE_" + role) // Add ROLE_ prefix
                .collect(Collectors.toList());
    }
}
