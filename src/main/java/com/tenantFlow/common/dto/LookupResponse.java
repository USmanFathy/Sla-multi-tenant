package com.tenantFlow.common.dto;

import java.util.UUID;

public record LookupResponse(
        UUID id,
        String name
) {}