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
@Table(name = "notification")
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Notification extends AbstractEntity {
    Long senderId;

    Long receiverId;

    String title;

    String content;

    Long threadId;

    String href;

    Integer isRead; // 0: Un read, 1 : Read

    /*public Notification(Long userId, String content, Long threadId) {
        this.userId = userId;
        this.content = content;
        this.threadId = threadId;
    }*/

    public Notification(Long id, Long senderId, Long receiverId, String title, String content, Long threadId, String href, Integer isRead, Long created) {
        setId(id);
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.title = title;
        this.content = content;
        this.threadId = threadId;
        this.href = href;
        this.isRead = isRead;
        setCreated(created);
    }
}
