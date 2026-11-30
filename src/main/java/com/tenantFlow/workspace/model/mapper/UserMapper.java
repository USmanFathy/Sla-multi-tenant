package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.storage.mapper.StorageUrlMapper;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.dto.response.UserResponse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
}