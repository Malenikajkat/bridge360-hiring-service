package ru.bridge360.http;

import com.sun.net.httpserver.Headers;
import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.domain.Role;

public record RequestContext(Role role, Long companyId) {

    public static RequestContext from(Headers headers) {
        String roleHeader = headers.getFirst("X-Role");
        if (roleHeader == null || roleHeader.isBlank()) {
            throw new BadRequestException("MISSING_ROLE", "X-Role header is required");
        }
        Role role;
        try {
            role = Role.valueOf(roleHeader.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("INVALID_ROLE", "X-Role must be recruiter or company");
        }
        Long companyId = null;
        if (role == Role.COMPANY) {
            String companyHeader = headers.getFirst("X-Company-Id");
            if (companyHeader == null || companyHeader.isBlank()) {
                throw new BadRequestException("MISSING_COMPANY", "X-Company-Id header is required for company role");
            }
            try {
                companyId = Long.parseLong(companyHeader.trim());
            } catch (NumberFormatException exception) {
                throw new BadRequestException("INVALID_COMPANY", "X-Company-Id must be a number");
            }
        }
        return new RequestContext(role, companyId);
    }
}
