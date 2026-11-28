package com.tenantFlow.tenant.context;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<Context> currentTenant =
            new ThreadLocal<>();

    private TenantContext() {
    }

    private record Context(
            String databaseName,
            UUID tenantId
    ) {}

    public static void set(String databaseName) {

        set(databaseName, null);
    }

    public static void set(
            String databaseName,
            UUID tenantId
    ) {

        currentTenant.set(
                new Context(databaseName, tenantId)
        );
    }

    public static String get() {

        Context context = currentTenant.get();

        return context == null
                ? null
                : context.databaseName();
    }

    public static UUID getTenantId() {

        Context context = currentTenant.get();

        return context == null
                ? null
                : context.tenantId();
    }

    public static void clear() {

        currentTenant.remove();
    }
}