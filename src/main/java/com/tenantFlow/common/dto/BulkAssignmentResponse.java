package com.tenantFlow.common.dto;

public record BulkAssignmentResponse(

        int requested,

        int added,

        int skipped

) {}