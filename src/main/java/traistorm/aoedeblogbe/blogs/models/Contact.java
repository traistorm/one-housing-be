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
@Table(name = "contact")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Contact extends AbstractEntity {
    String email; // Email nguoi gui contact

    String name; // Ten nguoi gui contact

    String content; // Noi dung
}
