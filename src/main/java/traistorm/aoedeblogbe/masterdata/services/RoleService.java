package traistorm.aoedeblogbe.masterdata.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.masterdata.models.Role;
import traistorm.aoedeblogbe.masterdata.repositories.RoleRepository;

@Service
public class RoleService extends CrudService<Role, Long> {
    private RoleRepository roleRepository;

    @Autowired
    public void setRoleRepository(RoleRepository roleRepository) {
        this.repository = this.roleRepository = roleRepository;
    }

    public Role findById(Long id) {
        if (roleRepository.findById(id).isPresent()) {
            return roleRepository.findById(id).get();
        }
        return null;
    }
}
