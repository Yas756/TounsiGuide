package com.tounsiguide.communityservice.notification;

import com.tounsiguide.communityservice.common.PageResponse;
import com.tounsiguide.communityservice.common.security.CurrentUser;
import com.tounsiguide.communityservice.notification.dto.NotificationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Notifications of the logged-in member. Every endpoint needs a login (401 otherwise). */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    /** Newest first. */
    @GetMapping
    public PageResponse<NotificationResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            CurrentUser user
    ) {
        return service.list(user, page, size);
    }

    /** {@code {"unread": 3}}: the number on the bell. */
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(CurrentUser user) {
        return Map.of("unread", service.unreadCount(user));
    }

    @PostMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id, CurrentUser user) {
        return service.markRead(id, user);
    }

    /** {@code {"updated": 3}}. */
    @PostMapping("/read-all")
    public Map<String, Integer> markAllRead(CurrentUser user) {
        return Map.of("updated", service.markAllRead(user));
    }
}
