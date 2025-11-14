package com.example.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    
    private final JwtGrantedAuthoritiesConverter defaultAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
    
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        
        // Create custom principal with additional claims
        CustomUserPrincipal principal = createUserPrincipal(jwt);
        
        return new JwtAuthenticationToken(jwt, authorities, principal);
    }
    
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // Get default scope-based authorities
        Collection<GrantedAuthority> scopeAuthorities = defaultAuthoritiesConverter.convert(jwt);
        
        // Extract custom authorities from JWT claims
        Collection<GrantedAuthority> customAuthorities = extractCustomAuthorities(jwt);
        
        // Combine all authorities
        return Stream.concat(
            scopeAuthorities != null ? scopeAuthorities.stream() : Stream.empty(),
            customAuthorities.stream()
        ).collect(Collectors.toSet());
    }
    
    private Collection<GrantedAuthority> extractCustomAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        
        // Extract roles from 'roles' claim
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null) {
            roles.forEach(role -> 
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
            );
        }
        
        // Extract permissions from 'permissions' claim
        List<String> permissions = jwt.getClaimAsStringList("permissions");
        if (permissions != null) {
            permissions.forEach(permission -> 
                authorities.add(new SimpleGrantedAuthority(permission))
            );
        }
        
        // Extract groups from 'groups' claim and convert to authorities
        List<String> groups = jwt.getClaimAsStringList("groups");
        if (groups != null) {
            groups.forEach(group -> 
                authorities.add(new SimpleGrantedAuthority("GROUP_" + group.toUpperCase()))
            );
        }
        
        // Extract realm roles (for Keycloak integration)
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null) {
            @SuppressWarnings("unchecked")
            List<String> realmRoles = (List<String>) realmAccess.get("roles");
            if (realmRoles != null) {
                realmRoles.forEach(role -> 
                    authorities.add(new SimpleGrantedAuthority("REALM_" + role.toUpperCase()))
                );
            }
        }
        
        // Extract resource access (for client-specific roles)
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            resourceAccess.forEach((clientId, clientAccess) -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> clientAccessMap = (Map<String, Object>) clientAccess;
                @SuppressWarnings("unchecked")
                List<String> clientRoles = (List<String>) clientAccessMap.get("roles");
                
                if (clientRoles != null) {
                    clientRoles.forEach(role -> 
                        authorities.add(new SimpleGrantedAuthority("CLIENT_" + clientId.toUpperCase() + "_" + role.toUpperCase()))
                    );
                }
            });
        }
        
        return authorities;
    }
    
    private CustomUserPrincipal createUserPrincipal(Jwt jwt) {
        return CustomUserPrincipal.builder()
            .userId(jwt.getSubject())
            .username(jwt.getClaimAsString("preferred_username"))
            .email(jwt.getClaimAsString("email"))
            .emailVerified(jwt.getClaimAsBoolean("email_verified"))
            .name(jwt.getClaimAsString("name"))
            .givenName(jwt.getClaimAsString("given_name"))
            .familyName(jwt.getClaimAsString("family_name"))
            .locale(jwt.getClaimAsString("locale"))
            .zoneInfo(jwt.getClaimAsString("zoneinfo"))
            .picture(jwt.getClaimAsString("picture"))
            .roles(jwt.getClaimAsStringList("roles"))
            .permissions(jwt.getClaimAsStringList("permissions"))
            .groups(jwt.getClaimAsStringList("groups"))
            .tenantId(jwt.getClaimAsString("tenant_id"))
            .organizationId(jwt.getClaimAsString("org_id"))
            .customClaims(extractCustomClaims(jwt))
            .build();
    }
    
    private Map<String, Object> extractCustomClaims(Jwt jwt) {
        Map<String, Object> customClaims = new HashMap<>();
        
        // Add any custom claims that aren't standard OIDC claims
        jwt.getClaims().forEach((key, value) -> {
            if (!isStandardClaim(key)) {
                customClaims.put(key, value);
            }
        });
        
        return customClaims;
    }
    
    private boolean isStandardClaim(String claimName) {
        // Standard OIDC and JWT claims
        Set<String> standardClaims = Set.of(
            "iss", "sub", "aud", "exp", "nbf", "iat", "jti", "azp",
            "name", "given_name", "family_name", "middle_name", "nickname",
            "preferred_username", "profile", "picture", "website",
            "email", "email_verified", "gender", "birthdate", "zoneinfo",
            "locale", "phone_number", "phone_number_verified",
            "address", "updated_at", "scope", "roles", "permissions", "groups"
        );
        
        return standardClaims.contains(claimName);
    }
}
