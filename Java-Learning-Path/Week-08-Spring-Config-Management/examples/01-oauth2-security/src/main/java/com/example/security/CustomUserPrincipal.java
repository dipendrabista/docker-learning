package com.example.security;

import java.util.List;
import java.util.Map;

public class CustomUserPrincipal {
    private final String userId;
    private final String username;
    private final String email;
    private final Boolean emailVerified;
    private final String name;
    private final String givenName;
    private final String familyName;
    private final String locale;
    private final String zoneInfo;
    private final String picture;
    private final List<String> roles;
    private final List<String> permissions;
    private final List<String> groups;
    private final String tenantId;
    private final String organizationId;
    private final Map<String, Object> customClaims;
    
    private CustomUserPrincipal(Builder builder) {
        this.userId = builder.userId;
        this.username = builder.username;
        this.email = builder.email;
        this.emailVerified = builder.emailVerified;
        this.name = builder.name;
        this.givenName = builder.givenName;
        this.familyName = builder.familyName;
        this.locale = builder.locale;
        this.zoneInfo = builder.zoneInfo;
        this.picture = builder.picture;
        this.roles = builder.roles;
        this.permissions = builder.permissions;
        this.groups = builder.groups;
        this.tenantId = builder.tenantId;
        this.organizationId = builder.organizationId;
        this.customClaims = builder.customClaims;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    // Getters
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Boolean getEmailVerified() { return emailVerified; }
    public String getName() { return name; }
    public String getGivenName() { return givenName; }
    public String getFamilyName() { return familyName; }
    public String getLocale() { return locale; }
    public String getZoneInfo() { return zoneInfo; }
    public String getPicture() { return picture; }
    public List<String> getRoles() { return roles; }
    public List<String> getPermissions() { return permissions; }
    public List<String> getGroups() { return groups; }
    public String getTenantId() { return tenantId; }
    public String getOrganizationId() { return organizationId; }
    public Map<String, Object> getCustomClaims() { return customClaims; }
    
    // Convenience methods
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
    
    public boolean hasPermission(String permission) {
        return permissions != null && permissions.contains(permission);
    }
    
    public boolean isInGroup(String group) {
        return groups != null && groups.contains(group);
    }
    
    public boolean isEmailVerified() {
        return emailVerified != null && emailVerified;
    }
    
    public String getDisplayName() {
        if (name != null && !name.trim().isEmpty()) {
            return name;
        }
        
        if (givenName != null && familyName != null) {
            return givenName + " " + familyName;
        }
        
        if (username != null && !username.trim().isEmpty()) {
            return username;
        }
        
        return email;
    }
    
    public Object getCustomClaim(String claimName) {
        return customClaims != null ? customClaims.get(claimName) : null;
    }
    
    @Override
    public String toString() {
        return "CustomUserPrincipal{" +
            "userId='" + userId + '\'' +
            ", username='" + username + '\'' +
            ", email='" + email + '\'' +
            ", name='" + name + '\'' +
            ", roles=" + roles +
            ", tenantId='" + tenantId + '\'' +
            '}';
    }
    
    public static class Builder {
        private String userId;
        private String username;
        private String email;
        private Boolean emailVerified;
        private String name;
        private String givenName;
        private String familyName;
        private String locale;
        private String zoneInfo;
        private String picture;
        private List<String> roles;
        private List<String> permissions;
        private List<String> groups;
        private String tenantId;
        private String organizationId;
        private Map<String, Object> customClaims;
        
        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }
        
        public Builder username(String username) {
            this.username = username;
            return this;
        }
        
        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder emailVerified(Boolean emailVerified) {
            this.emailVerified = emailVerified;
            return this;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder givenName(String givenName) {
            this.givenName = givenName;
            return this;
        }
        
        public Builder familyName(String familyName) {
            this.familyName = familyName;
            return this;
        }
        
        public Builder locale(String locale) {
            this.locale = locale;
            return this;
        }
        
        public Builder zoneInfo(String zoneInfo) {
            this.zoneInfo = zoneInfo;
            return this;
        }
        
        public Builder picture(String picture) {
            this.picture = picture;
            return this;
        }
        
        public Builder roles(List<String> roles) {
            this.roles = roles;
            return this;
        }
        
        public Builder permissions(List<String> permissions) {
            this.permissions = permissions;
            return this;
        }
        
        public Builder groups(List<String> groups) {
            this.groups = groups;
            return this;
        }
        
        public Builder tenantId(String tenantId) {
            this.tenantId = tenantId;
            return this;
        }
        
        public Builder organizationId(String organizationId) {
            this.organizationId = organizationId;
            return this;
        }
        
        public Builder customClaims(Map<String, Object> customClaims) {
            this.customClaims = customClaims;
            return this;
        }
        
        public CustomUserPrincipal build() {
            return new CustomUserPrincipal(this);
        }
    }
}
