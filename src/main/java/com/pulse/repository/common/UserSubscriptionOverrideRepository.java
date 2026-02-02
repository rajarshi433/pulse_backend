package com.pulse.repository.common;

import com.pulse.model.entity.common.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSubscriptionOverrideRepository extends JpaRepository<UserSubscription, Long> {
}
