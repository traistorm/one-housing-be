package traistorm.aoedeblogbe.masterdata.repositories;

import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.masterdata.models.UserRole;

import java.util.List;

@Repository
public interface UserRoleRepository extends CustomJpaRepository<UserRole, Long> {
    List<UserRole> findAllByUserId(Long userId);
}
