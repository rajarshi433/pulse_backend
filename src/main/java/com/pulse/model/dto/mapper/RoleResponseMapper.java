package com.pulse.model.dto.mapper;

import com.pulse.model.dto.response.RoleResponse;
import com.pulse.model.entity.tenant.Role;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleResponseMapper {

    RoleResponse toDto(Role role);
    List<RoleResponse> toDtoList(List<Role> roles);
}
