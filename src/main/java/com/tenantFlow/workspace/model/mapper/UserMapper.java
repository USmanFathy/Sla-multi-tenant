package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.storage.mapper.StorageUrlMapper;
import com.tenantFlow.workspace.model.dto.request.UpdateProfileRequest;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = StorageUrlMapper.class
)
public interface UserMapper {

    @Mapping(
            target = "avatarUrl",
            source = "avatarKey",
            qualifiedByName = "toStorageUrl"
    )
    @Mapping(
            target = "roleId",
            source = "role.id"
    )
    @Mapping(
            target = "role",
            source = "role.name"
    )
    UserResponse toResponse(User user);
    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "name", source = "name")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "phone", source = "phone")
    void updateProfile(
            UpdateProfileRequest request,
            @MappingTarget User user
    );
}