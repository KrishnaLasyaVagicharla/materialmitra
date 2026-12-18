package com.materialmitra.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.NotificationResponse;
import com.materialmitra.entity.Notification;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.NotificationRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Called by other services when something happens
    @Transactional
    public void notify(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message.length() > 255 ? message.substring(0, 255) : message);
        n.setReadFlag(false);
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine(String email) {
        User user = findUser(email);
        return notificationRepository.findTop20ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(NotificationResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(String email) {
        User user = findUser(email);
        return notificationRepository.countByUserIdAndReadFlagFalse(user.getId());
    }

    @Transactional
    public void markAllRead(String email) {
        User user = findUser(email);
        List<Notification> list = notificationRepository
                .findTop20ByUserIdOrderByCreatedAtDesc(user.getId());
        list.forEach(n -> n.setReadFlag(true));
        notificationRepository.saveAll(list);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
    }
}