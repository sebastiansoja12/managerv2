package com.warehouse.e2e.security;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.e2e.base.E2EUser;

public final class AccessRules {

    private AccessRules() {
    }

    public static boolean allows(final AccessUserControl accessRule, final E2EUser user) {
        if (AccessAudience.PLATFORM_OWNER.equals(accessRule.audience())) {
            return false;
        }
        if (!user.level().isAtLeast(accessRule.minimumLevel())) {
            return false;
        }
        final Set<String> required = Stream.concat(Arrays.stream(accessRule.value()),
                        Arrays.stream(accessRule.permissions()).map(UserPermission::name))
                .filter(permission -> !permission.isBlank())
                .collect(Collectors.toSet());
        final Set<String> granted = user.permissions().stream().map(UserPermission::name).collect(Collectors.toSet());
        if (required.isEmpty()) {
            return true;
        }
        return accessRule.requireAllPermissions() ? granted.containsAll(required)
                : required.stream().anyMatch(granted::contains);
    }
}
