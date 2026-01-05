package traistorm.aoedeblogbe.security.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import traistorm.aoedeblogbe.masterdata.models.Role;
import traistorm.aoedeblogbe.masterdata.models.User;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAndRole {
    private User user;

    private List<Role> roleList = new ArrayList<>();
}
