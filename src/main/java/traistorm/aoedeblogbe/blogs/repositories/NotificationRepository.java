package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Notification;
import traistorm.aoedeblogbe.core.CustomJpaRepository;

@Repository
public interface NotificationRepository extends CustomJpaRepository<Notification, Long> {
    @Query("Select new Notification (n.id, n.senderId, n.receiverId, n.title, n.content, n.threadId, n.href, n.isRead, n.created) from Notification n " +
            "WHERE n.receiverId = :userId")
    Page<Notification> getNotifications(Long userId, Pageable pageable);

    @Query("Select count (*) from Notification n Where n.receiverId = :userId and n.isRead = 0")
    Integer fetchNumberNotification(Long userId);
}
