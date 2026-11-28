package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.storage.mapper.StorageUrlMapper;
import com.tenantFlow.workspace.model.dto.response.AuthUserResponse;

import org.mapstruct.*;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = StorageUrlMapper.class,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface AuthUserMapper {

    @Mapping(
            target = "avatarUrl",
            source = "avatarKey",
            qualifiedByName = "toStorageUrl"
    )
    @Mapping(
            target = "permissions",
            source = "authorities",
            qualifiedByName = "toPermissions"
    )
    AuthUserResponse toResponse(TenantUserDetails user);

    @Named("toPermissions")
    default List<String> toPermissions(
            Collection<? extends GrantedAuthority> authorities
    ) {

        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }
}