package traistorm.aoedeblogbe.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.models.UserRole;
import traistorm.aoedeblogbe.masterdata.services.RoleService;
import traistorm.aoedeblogbe.masterdata.services.UserRoleService;
import traistorm.aoedeblogbe.masterdata.services.UserService;
import traistorm.aoedeblogbe.security.models.CustomUserDetail;
import traistorm.aoedeblogbe.security.models.UserAndRole;

import java.util.List;

@Service
public class UserDetailService implements UserDetailsService {
    @Lazy
    @Autowired
    private UserService userService;
    @Autowired
    UserRoleService userRoleService;
    @Autowired
    RoleService roleService;

    @Transactional
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findByUsername(username);
        List<UserRole> userRoleList = userRoleService.findAllByUserId(user.getId());
        UserAndRole userAndRole = new UserAndRole();
        for (UserRole userRole : userRoleList)
        {
            userAndRole.getRoleList().add(roleService.findById(userRole.getRoleId()));
        }
        //System.out.println(userRoleList.size());
        userAndRole.setUser(user);

        return new CustomUserDetail(userAndRole, user);
    }
    public UserDetails loadUserById(Long userId) {
        //System.out.println("Test");
        User user = userService.findById(userId);
        List<UserRole> userRoleList = userRoleService.findAllByUserId(user.getId());
        UserAndRole userAndRole = new UserAndRole();
        for (UserRole userRole : userRoleList) {
            userAndRole.getRoleList().add(roleService.findById(userRole.getRoleId()));
        }
        userAndRole.setUser(user);

        return new CustomUserDetail(userAndRole, user);
    }
}

