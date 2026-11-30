package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.storage.mapper.StorageUrlMapper;
import com.tenantFlow.workspace.model.dto.response.RegistrationResponse;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.dto.request.RegisterRequest;

import org.mapstruct.*;

@Mapper(componentModel = "spring",  uses = StorageUrlMapper.class)
public interface RegistrationMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    UserRegistrationRequest toEntity(
            RegisterRequest request
    );


    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "password", source = "passwordHash")
    @Mapping(target = "avatarKey", source = "avatarKey")
    User toUser(UserRegistrationRequest registration);
    @Mapping(
            target = "reviewedById",
            source = "reviewedBy.id"
    )
    @Mapping(
            target = "avatarUrl",
            source = "avatarKey",
            qualifiedByName = "toStorageUrl"
    )
    RegistrationResponse toResponse(
            UserRegistrationRequest registration
    );

    @Named("toRegistrationAvatarUrl")
    default String toRegistrationAvatarUrl(
            UserRegistrationRequest registration
    ) {

        if (registration.getAvatarKey() == null
                || registration.getAvatarKey().isBlank()) {

            return null;
        }

        return "/api/registration-requests/"
                + registration.getId()
                + "/avatar";
    }

}