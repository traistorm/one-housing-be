package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.blogs.models.Notification;
import traistorm.aoedeblogbe.blogs.services.NotificationService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;
import traistorm.aoedeblogbe.security.models.CustomUserDetail;

@RestController
@RequestMapping("/api/notification")
public class NotificationEndpoint extends CrudApiEndpoint<Notification, Long> {
    Logger logger = LoggerFactory.getLogger(NotificationEndpoint.class);
    private NotificationService notificationService;

    public NotificationEndpoint(NotificationService service) {
        super(service);
        this.notificationService = service;
        this.baseUrl = "/api/notification";
    }

    @GetMapping("/get-notifications")
    public ResponseEntity<Page<Notification>> getNotifications(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                                               @RequestParam Integer page,
                                                               @RequestParam Integer size) {
        return new ResponseEntity<>(notificationService.getNotifications(customUserDetail.getUser().getId(), PageRequest.of(page, size)), HttpStatus.OK);
    }

    @GetMapping("/fetch-number-notification")
    public ResponseEntity<Integer> fetchNumberNotification(@AuthenticationPrincipal CustomUserDetail customUserDetail) {
        return new ResponseEntity<>(notificationService.fetchNumberNotification(customUserDetail.getUser().getId()), HttpStatus.OK);
    }

    @PostMapping("/mark-as-read-notification")
    public void maskAsReadNotification(@RequestParam("notificationId") Long notificationId) {
        notificationService.maskAsReadNotification(notificationId);
    }
}
