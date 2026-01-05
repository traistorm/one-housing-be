package traistorm.aoedeblogbe.masterdata.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.constants.RoleConstant;
import traistorm.aoedeblogbe.core.AbstractEntity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.Objects;

@Entity
@Table(name = "user")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends AbstractEntity {
    String username;

    String fullName;

    String password;

    Long lastActive;

    String description;

    Long dateOfBirth;

    String email;

    String story;

    String avatarUrl;

    String followers;

    String from;

    String live;

    String bio; // Tiểu sử

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    Boolean isAdmin;

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    String role;

    public User(Long id, String fullName, String username, String avatarUrl, String bio, String email) {
        setId(id);
        this.fullName = fullName;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.email = email;
    }

    public User(Long id, String fullName, String username, String avatarUrl) {
        setId(id);
        this.fullName = fullName;
        this.username = username;
        this.avatarUrl = avatarUrl;
    }

    public User(Long id, String fullName, String username, String avatarUrl, String email, String bio, Integer active, String role) {
        setId(id);
        this.fullName = fullName;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.email = email;
        setActive(active);
        this.isAdmin = Objects.equals(role, RoleConstant.ROLE_ADMIN);
    }
}
