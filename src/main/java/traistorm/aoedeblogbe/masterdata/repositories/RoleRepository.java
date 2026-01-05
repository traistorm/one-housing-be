package traistorm.aoedeblogbe.masterdata.repositories;

import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.masterdata.models.Role;

import java.util.List;

@Repository
public interface RoleRepository extends CustomJpaRepository<Role, Long> {
    List<Role> findAllById(Long id);

    Role findByName(String name);
}
