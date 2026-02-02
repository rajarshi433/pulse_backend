package com.pulse.service.common;

import com.pulse.model.entity.tenant.UserRoleMap;
import com.pulse.repository.tenant.UserRoleMapRepository;
import com.pulse.util.LoggerUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GetUserRolesService {

    private final UserRoleMapRepository userRoleMapRepository;

    public GetUserRolesService(UserRoleMapRepository userRoleMapRepository) {
        this.userRoleMapRepository = userRoleMapRepository;
    }

    public Map<Long, String> getUserRolesByGlobalUserId(Long globalUserId) {

        LoggerUtil.info(GetUserRolesService.class, "Inside:: getUserRolesByGlobalUserId:: globalUserId = {}",
                globalUserId);

        List<UserRoleMap> userRoleMaps = userRoleMapRepository.getUserRolesByGlobalUserId(globalUserId);

        Map<Long, String> roles = new HashMap<>();

        for (UserRoleMap userRoleMap : userRoleMaps) {
            roles.put(userRoleMap.getId(), userRoleMap.getRoleName());
        }

        return roles;
    }
}
