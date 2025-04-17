package tn.esprit.pidev4.User.Security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomJwtGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // You can choose "realm_access" or "resource_access" depending on where your roles are.

        // Option 1: If using realm roles
        Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
        List<String> roles = (List<String>) realmAccess.get("roles");

        // Option 2: If using client-specific roles (like your "Pidev4-rest-api" client)
    /*
    Map<String, Object> resourceAccess = (Map<String, Object>) jwt.getClaims().get("resource_access");
    Map<String, Object> client = (Map<String, Object>) resourceAccess.get("Pidev4-rest-api");
    List<String> roles = (List<String>) client.get("roles");
    */

        System.out.println("Roles from JWT: ");
        roles.forEach(System.out::println);

        return roles.stream()
                .map(role -> (GrantedAuthority) () -> "ROLE_" + role)
                .collect(Collectors.toList());
    }

}
