package com.pulse.service.tenant.impl;

import com.pulse.constants.enums.TenantProvisioningStatus;
import com.pulse.model.dto.request.AcceptJoinRequest;
import com.pulse.model.dto.request.RoleListRequest;
import com.pulse.model.entity.common.TenantRegistry;
import com.pulse.model.entity.common.User;
import com.pulse.model.entity.common.UserTenantMap;
import com.pulse.model.entity.tenant.JoinRequest;
import com.pulse.model.entity.tenant.Role;
import com.pulse.model.entity.tenant.TenantUser;
import com.pulse.model.entity.tenant.UserRoleMap;
import com.pulse.repository.common.GlobalUserRepository;
import com.pulse.repository.common.TenantRegistryRepository;
import com.pulse.repository.common.UserTenantMapRepository;
import com.pulse.repository.tenant.JoinRequestRepository;
import com.pulse.repository.tenant.RoleRepository;
import com.pulse.repository.tenant.TenantUserRepository;
import com.pulse.repository.tenant.UserRoleMapRepository;
import com.pulse.security.context.AuthenticatedUser;
import com.pulse.security.context.TenantContext;
import com.pulse.service.common.GetUserRolesService;
import com.pulse.service.tenant.JoinTenantService;
import com.pulse.api.ApiResponse;
import com.pulse.util.LoggerUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class JoinTenantServiceImpl implements JoinTenantService {

    private final TenantRegistryRepository tenantRegistryRepository;
    private final GlobalUserRepository globalUserRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final UserTenantMapRepository userTenantMapRepository;
    private final UserRoleMapRepository userRoleMapRepository;
    private final TenantUserRepository tenantUserRepository;
    private final RoleRepository roleRepository;
    private final GetUserRolesService getUserRolesService;


    public JoinTenantServiceImpl(TenantRegistryRepository tenantRegistryRepository, GlobalUserRepository globalUserRepository, JoinRequestRepository joinRequestRepository, UserTenantMapRepository userTenantMapRepository, RoleRepository roleRepository, UserRoleMapRepository userRoleMapRepository, TenantUserRepository tenantUserRepository, GetUserRolesService getUserRolesService) {
        this.tenantRegistryRepository = tenantRegistryRepository;
        this.globalUserRepository = globalUserRepository;
        this.joinRequestRepository = joinRequestRepository;
        this.userTenantMapRepository = userTenantMapRepository;
        this.userRoleMapRepository = userRoleMapRepository;
        this.tenantUserRepository = tenantUserRepository;
        this.roleRepository = roleRepository;
        this.getUserRolesService = getUserRolesService;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<?>> handleJoinRequest(String joinCode) {
        /*
        * Check if user already has an active request pending
        * Check if user already exists in the tenant using gt_user_tenant_map
        * Fetch tenant by join code from gt_tenant_registry
        * Insert user into t_join_request
        */

        LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: handleJoinRequest");

        TenantRegistry tenantRegistry = tenantRegistryRepository.findByJoinCodeAndStatus(joinCode,
                        TenantProvisioningStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tenant exists"));

        Long authenticatedUserId = AuthenticatedUser.getCurrentUserId();

        /* Check if user already has an active request pending: Start */
        JoinRequest prevJoinRequest = joinRequestRepository.findByUserId(authenticatedUserId)
                .orElse(null);

        if (prevJoinRequest != null && prevJoinRequest.getExpiresAt().isAfter(Instant.now())) {
            throw new RuntimeException("Already have an active request pending");
        }
        /* Check if user already has an active request pending: End */

        /* Check if user exists: Start */
        boolean isExist = userTenantMapRepository.existsByTenantCodeAndUserId(tenantRegistry.getTenantCode(), authenticatedUserId);

        if (isExist) {
            LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: isExist");
            throw new RuntimeException("User is already part of tenant");
        }
        /* Check if user exists: End */

        /* Insert user into t_join_request: Start */
        User user = globalUserRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found"));

        JoinRequest joinRequest = new JoinRequest();
        joinRequest.setUser(user);
        joinRequest.setExpiresAt(Instant.now().plusSeconds(60 * 60 * 24)); // 1 Day
        joinRequestRepository.save(joinRequest);
        /* Insert user into t_join_request: End */

        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        null
                ),
                HttpStatus.CREATED
        );

    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<?>> handleRequestAccept(AcceptJoinRequest acceptJoinRequest) {
        /*
        * Check expiration of the request
        * Only roles (OWNER, SUPERUSER) can perform this service
        * Verify if all the requested roles exist
        * Insert into t_tenant_user
        * Insert only for the roles in t_user_role_map for roles that is not present for the user in t_tenant_user
        * Insert into gt_user_tenant_map
        * Delete user from t_join_request table
        */

        /* Checking whether the logged-in user is authorized to perform this operation: Start */
        Map<Long, String> roles = getUserRolesService.getUserRolesByGlobalUserId(AuthenticatedUser.getCurrentUserId());
        LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: handleRequestAccept:: roles = {}", roles);

        if (!roles.values().stream().anyMatch(r -> r.equals("OWNER") || r.equals("SUPERUSER"))) {
            throw new RuntimeException("You don't have permission to perform this task");
        }
        /* Checking whether the logged-in user is authorized to perform this operation: End */

        /* Check expiration: Start */
        JoinRequest request = joinRequestRepository.findById(acceptJoinRequest.getJoinRequestId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request:: No " +
                        "join request found"));

        if (request.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Request expired");
        }
        /* Check expiration: End */

        /* Validate if request is made for the correct user: Start */
        if (request.getUser().getId() != acceptJoinRequest.getUserId()) {
            throw new RuntimeException("No join request is present for the user");
        }
        /* Validate if request is made for the correct user: End */

        Long globalUserId = acceptJoinRequest.getUserId();
        List<RoleListRequest> requestedRoles = acceptJoinRequest.getRoles();

        Map<Long, String> requestedRolesMap =
                requestedRoles.stream()
                        .collect(Collectors.toMap(
                                RoleListRequest::getRoleId,
                                RoleListRequest::getRoleName,
                                (existing, replacement) -> existing
                        ));

        /* Validate all roles: Start */
        List<Role> roleList = roleRepository.findAllById(requestedRolesMap.keySet());

        LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: handleRequestAccept:: requestedRoleMap = {}",
                requestedRolesMap);
        LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: handleRequestAccept:: roleList = {}",
                roleList.stream().map(role -> role.getId()).toList());

        if (requestedRolesMap.size() != roleList.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more role requested does not exist" +
                    " for your tenant");
        };

        Map<Long, Role> validatedRolesMap = new HashMap<>();

        for (Long requestedRoleId: requestedRolesMap.keySet()) {
            for (Role role: roleList) {
                if (requestedRoleId == role.getId()) {
                    validatedRolesMap.put(role.getId(), role);
                }
            }
        }
        /* Validate all roles: End */

        /* Insert into t_tenant_user if the user does not exist: Start */
        boolean isExist = tenantUserRepository.existsByUserId(acceptJoinRequest.getUserId());

        if (isExist) {
            throw new RuntimeException("User is already part of the tenant");
        }

        User user = globalUserRepository.findById(acceptJoinRequest.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found"));


        TenantUser tenantUser = new TenantUser();
        tenantUser.setUser(user);
        tenantUser.setActive(true);
        TenantUser savedTenantUser = tenantUserRepository.save(tenantUser);

        List<UserRoleMap> userRoleMaps = new ArrayList<>();

        for (Map.Entry<Long, Role> entry: validatedRolesMap.entrySet()) {
            UserRoleMap userRoleMap = new UserRoleMap();
            userRoleMap.setTenantUser(savedTenantUser);
            userRoleMap.setRole(entry.getValue());
            userRoleMap.setRoleName(entry.getValue().getRoleName());

            userRoleMaps.add(userRoleMap);
        }

        userRoleMapRepository.saveAll(userRoleMaps);
        /* Insert into t_tenant_user if the user does not exist: End */

        /* Insert into gt_user_tenant_map: Start */
        TenantRegistry tenantRegistry = tenantRegistryRepository.findByTenantSchema(TenantContext.getSchema())
                .orElseThrow( () ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request")
                );

        LoggerUtil.info(JoinTenantServiceImpl.class, "Inside:: handleRequestAccept:: tenantCode = {}",
                tenantRegistry.getTenantCode());

        UserTenantMap userTenantMap = new UserTenantMap();
        userTenantMap.setTenantCode(tenantRegistry.getTenantCode());
        userTenantMap.setUser(user);
        userTenantMapRepository.save(userTenantMap);
        /* Insert into gt_user_tenant_map: End */

        /* Delete from t_join_request: Start */
        Long deleteCount = joinRequestRepository.deleteByUserId(user.getId());

        if (deleteCount != 1) {
            throw new RuntimeException("Something went wrong");
        }
        /* Delete from t_join_request: End */

        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        null
                ),
                HttpStatus.CREATED
        );
    }
}
