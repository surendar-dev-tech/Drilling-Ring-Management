package com.drilling.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Long getCurrentCompanyId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null || !(auth.getPrincipal() instanceof CompanyUserDetails)) {
            return null;
        }
        return ((CompanyUserDetails) auth.getPrincipal()).getCompanyId();
    }

    public static CompanyUserDetails getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CompanyUserDetails) {
            return (CompanyUserDetails) auth.getPrincipal();
        }
        return null;
    }
}
