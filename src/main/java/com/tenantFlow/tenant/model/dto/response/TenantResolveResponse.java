package com.tenantFlow.tenant.model.dto.response;

public record TenantResolveResponse(

        String name,

        String slug,

        String domain,

        Branding branding

) {

    public record Branding(

            String logoUrl,

            String faviconUrl,

            String primaryColor,

            String secondaryColor

    ) {
    }
}