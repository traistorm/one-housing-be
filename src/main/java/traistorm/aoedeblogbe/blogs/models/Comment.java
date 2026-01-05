package traistorm.aoedeblogbe.blogs.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.core.AbstractEntity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "comment")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Comment extends AbstractEntity {
    Long postId; // Post id

    Long userId; // User comment

    String content;

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    String fullName;

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    String avatarUrl;
}
