package com.it_chhean.ecommerce.identity.application.mapper;

import com.it_chhean.ecommerce.identity.application.dto.request.RegisterRequest;
import com.it_chhean.ecommerce.identity.application.dto.request.UserRequest;
import com.it_chhean.ecommerce.identity.application.dto.response.UserResponse;
import com.it_chhean.ecommerce.identity.domain.model.User;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "username", source = "username", qualifiedByName = "trim")
    @Mapping(target = "email", source = "email", qualifiedByName = "normalizeEmail")
    User toEntity(RegisterRequest request);

    @Mapping(target = "firstName", source = "firstName", qualifiedByName = "trim")
    @Mapping(target = "lastName", source = "lastName", qualifiedByName = "trim")
    @Mapping(target = "phoneNumber", source = "phoneNumber", qualifiedByName = "trim")
    void updateEntity(UserRequest request, @MappingTarget User user);

    @Condition
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @Named("trim")
    default String trim(String value) {
        return value == null ? null : value.trim();
    }

    @Named("normalizeEmail")
    default String normalizeEmail(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }
}
