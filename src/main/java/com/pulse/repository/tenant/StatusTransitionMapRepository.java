package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.StatusTransitionMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusTransitionMapRepository extends JpaRepository<StatusTransitionMap, Long>{

}
