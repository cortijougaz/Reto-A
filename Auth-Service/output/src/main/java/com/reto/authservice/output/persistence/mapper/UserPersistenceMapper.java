package com.reto.authservice.output.persistence.mapper;

import com.reto.authservice.core.domain.User;
import com.reto.authservice.output.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserPersistenceMapper {

    User toDomain(UserEntity entity);
}
