package traistorm.aoedeblogbe.masterdata.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import traistorm.aoedeblogbe.core.AbstractEntity;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "user_role")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRole extends AbstractEntity {
    private Long id;

    private Long userId;

    private Long roleId;
}
