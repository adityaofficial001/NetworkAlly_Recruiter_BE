package com.networkally.recruiter.service;

import com.networkally.recruiter.exception.ResourceNotFoundException;
import com.networkally.recruiter.model.AppNotification;
import com.networkally.recruiter.repository.AppNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final AppNotificationRepository notificationRepository;

    public void push(String ownerUserId, String message) {
        notificationRepository.save(AppNotification.builder()
                .ownerUserId(ownerUserId)
                .message(message)
                .read(false)
                .build());
    }

    public List<AppNotification> latest(String ownerUserId) {
        return notificationRepository.findTop5ByOwnerUserIdOrderByCreatedAtDesc(ownerUserId);
    }

    public boolean caughtUp(String ownerUserId) {
        return notificationRepository.findByOwnerUserIdAndReadFalse(ownerUserId).isEmpty();
    }

    public void markRead(String ownerUserId, String id) {
        AppNotification notification = notificationRepository.findByIdAndOwnerUserId(id, ownerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    public void markAllRead(String ownerUserId) {
        List<AppNotification> unread = notificationRepository.findByOwnerUserIdAndReadFalse(ownerUserId);
        unread.forEach(item -> item.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
