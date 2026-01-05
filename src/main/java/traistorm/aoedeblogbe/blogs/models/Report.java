package traistorm.aoedeblogbe.blogs.models;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.core.AbstractEntity;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "report")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Report extends AbstractEntity {
    Integer type;

    Long parentId; // ID post, comment

    String date; // DD/mm/yyyy

    public Report(Long id, Integer type, Long parentId, String date) {
        setId(id);
        this.type = type;
        this.parentId = parentId;
        this.date = date;
    }
}
