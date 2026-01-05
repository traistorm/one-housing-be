package traistorm.aoedeblogbe.masterdata.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.masterdata.models.UserRole;
import traistorm.aoedeblogbe.masterdata.repositories.UserRoleRepository;

import java.util.List;

@Service
public class UserRoleService extends CrudService<UserRole, Long> {
    private UserRoleRepository userRoleRepository;

    @Autowired
    public void setUserRoleRepository(UserRoleRepository userRoleRepository) {
        this.repository = this.userRoleRepository = userRoleRepository;
    }

    public List<UserRole> findAllByUserId(Long userId)
    {
        return userRoleRepository.findAllByUserId(userId);
    }
}
