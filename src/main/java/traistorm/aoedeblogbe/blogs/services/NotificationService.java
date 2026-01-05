package traistorm.aoedeblogbe.blogs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.Notification;
import traistorm.aoedeblogbe.blogs.models.Post;
import traistorm.aoedeblogbe.blogs.repositories.NotificationRepository;
import traistorm.aoedeblogbe.constants.NotificationTemplate;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class NotificationService extends CrudService<Notification, Long> {
    NotificationRepository notificationRepository;

    private UserRepository userRepository;

    @Autowired
    public void setNotificationRepository(NotificationRepository notificationRepository) {
        this.repository = this.notificationRepository = notificationRepository;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Page<Notification> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.getNotifications(userId, pageable);
    }

    public Integer fetchNumberNotification(Long userId) {
        return notificationRepository.fetchNumberNotification(userId);
    }

    public void maskAsReadNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (Objects.nonNull(notification)) {
            notification.setIsRead(1);
            notificationRepository.save(notification);
        }
    }

    public void pushNotificationAfterCreatePost(Post post) {
        User author = userRepository.findById(post.getAuthorId()).orElse(null);
        if (Objects.nonNull(author)) {
            List<Notification> notifications = new ArrayList<>();
            List<User> users = userRepository.findAll();
            for (User user : users) {
                if (!Objects.equals(post.getAuthorId(), user.getId())) {
                    Notification notification = new Notification();
                    notification.setSenderId(post.getAuthorId());
                    notification.setReceiverId(user.getId());
                    notification.setThreadId(post.getId());
                    notification.setIsRead(0);
                    notification.setContent(post.getTitle());
                    notification.setTitle(NotificationTemplate.NOTIFICATION_CREATE_POST_TEMPLATE.replace("{sender}", author.getFullName()));
                    notification.setHref("/article/" + post.getTitle().replaceAll(" ", "-").toLowerCase());
                    notifications.add(notification);
                }
            }
            create(notifications);
        }
    }
}
