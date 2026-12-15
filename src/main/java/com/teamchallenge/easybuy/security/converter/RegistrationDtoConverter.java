package com.teamchallenge.easybuy.security.converter;

import com.teamchallenge.easybuy.openapi.dto.UserRegistrationRequest;
import com.teamchallenge.easybuy.user.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegistrationDtoConverter {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "stripeCustomerToken", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "accountNonExpired", ignore = true)
    @Mapping(target = "accountNonLocked", ignore = true)
    @Mapping(target = "credentialsNonExpired", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    @Mapping(target = "birthDate", ignore = true)
    @Mapping(target = "phoneNumber", ignore = true)
    @Mapping(target = "emailVerified", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(
            target = "firstName",
            expression = "java(userRegistrationRequest.getFirstName() != null && !userRegistrationRequest.getFirstName().isBlank() ? userRegistrationRequest.getFirstName().trim() : \"User\")"
    )
    @Mapping(
            target = "lastName",
            expression = "java(userRegistrationRequest.getLastName() != null && !userRegistrationRequest.getLastName().isBlank() ? userRegistrationRequest.getLastName().trim() : \"User\")"
    )
    UserEntity toEntity(UserRegistrationRequest userRegistrationRequest);
}