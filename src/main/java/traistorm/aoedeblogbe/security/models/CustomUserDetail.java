package traistorm.aoedeblogbe.security.models;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import traistorm.aoedeblogbe.masterdata.models.Role;
import traistorm.aoedeblogbe.masterdata.models.User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CustomUserDetail implements UserDetails {
    User user;

    UserAndRole userAndRole;

    List<GrantedAuthority> authorityList = new ArrayList<>();

    public CustomUserDetail(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public CustomUserDetail(UserAndRole userAndRole, User user) {
        this.userAndRole = userAndRole;
        this.user = user;
    }

    public UserAndRole getUserAndRole() {
        return userAndRole;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorityList = new ArrayList<>();
        for (Role role : userAndRole.getRoleList())
        {
            authorityList.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
        }
        // System.out.println(authorityList);
        return authorityList;
    }

    @Override
    public String getPassword() {
        return userAndRole.getUser().getPassword();
    }

    @Override
    public String getUsername() {
        return userAndRole.getUser().getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}