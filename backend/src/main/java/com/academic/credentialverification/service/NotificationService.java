package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.NotificationRequest;
import com.academic.credentialverification.entity.Notification;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.repository.NotificationRepository;
import com.academic.credentialverification.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing student notifications
 * Handles both email and in-app notification mechanisms
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    private final NotificationRepository notificationRepository;
    private final StudentRepository studentRepository;
    private final EmailService emailService;
    
    @Autowired
    public NotificationService(NotificationRepository notificationRepository,
                             StudentRepository studentRepository,
                             EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.studentRepository = studentRepository;
        this.emailService = emailService;
    }
    
    /**
     * Send notification to a student about credential issuance
     * @param studentId The student's ID
     * @param credentialHash The credential hash
     * @param universityName The issuing university name
     * @param degreeProgram The degree program
     */
    @Transactional(noRollbackFor = Exception.class)
    public void notifyCredentialIssued(Long studentId, String credentialHash, String universityName, String degreeProgram) {
        try {
            Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));
            
            String subject = "New Academic Credential Issued";
            String message = String.format(
                "Congratulations! A new academic credential has been issued for your %s degree from %s. " +
                "You can view and manage your credentials in your student portal. " +
                "Credential Hash: %s",
                degreeProgram, universityName, credentialHash
            );
            
            // Create in-app notification
            Notification notification = new Notification(
                student, subject, message, "CREDENTIAL_ISSUED", credentialHash
            );
            notificationRepository.save(notification);
            
            // Send email notification
            try {
                emailService.sendCredentialIssuedEmail(
                    student.getPrimaryEmail(),
                    student.getDisplayName(),
                    subject,
                    message,
                    universityName,
                    degreeProgram,
                    credentialHash
                );
                logger.info("Email notification sent to student {} for credential {}", studentId, credentialHash);
            } catch (Exception e) {
                logger.error("Failed to send email notification to student {}: {}", studentId, e.getMessage());
                // Don't fail the entire operation if email fails
            }
            
            logger.info("Notification sent to student {} for credential issuance: {}", studentId, credentialHash);
            
        } catch (Exception e) {
            logger.error("Failed to send credential issuance notification to student {}: {}", studentId, e.getMessage());
            // Don't throw exception to avoid transaction rollback - just log the error
        }
    }
    
    /**
     * Send notification to a student about credential revocation
     * @param studentId The student's ID
     * @param credentialHash The credential hash
     * @param universityName The issuing university name
     * @param reason The revocation reason
     */
    @Transactional(noRollbackFor = Exception.class)
    public void notifyCredentialRevoked(Long studentId, String credentialHash, String universityName, String reason) {
        try {
            Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));
            
            String subject = "Academic Credential Revoked";
            String message = String.format(
                "Important: Your academic credential from %s has been revoked. " +
                "Reason: %s. Please contact your institution for more information. " +
                "Credential Hash: %s",
                universityName, reason, credentialHash
            );
            
            // Create in-app notification
            Notification notification = new Notification(
                student, subject, message, "CREDENTIAL_REVOKED", credentialHash
            );
            notificationRepository.save(notification);
            
            // Send email notification
            try {
                emailService.sendCredentialRevokedEmail(
                    student.getPrimaryEmail(),
                    student.getDisplayName(),
                    subject,
                    message,
                    universityName,
                    reason,
                    credentialHash
                );
                logger.info("Email notification sent to student {} for credential revocation {}", studentId, credentialHash);
            } catch (Exception e) {
                logger.error("Failed to send email notification to student {}: {}", studentId, e.getMessage());
                // Don't fail the entire operation if email fails
            }
            
            logger.info("Revocation notification sent to student {} for credential: {}", studentId, credentialHash);
            
        } catch (Exception e) {
            logger.error("Failed to send credential revocation notification to student {}: {}", studentId, e.getMessage());
            // Don't throw exception to avoid transaction rollback - just log the error
        }
    }
    
    /**
     * Send custom notification to a student
     * @param request The notification request
     */
    @Transactional
    public void sendCustomNotification(NotificationRequest request) {
        try {
            Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + request.getStudentId()));
            
            // Create in-app notification
            Notification notification = new Notification(
                student, request.getSubject(), request.getMessage(), "SYSTEM_MESSAGE", request.getCredentialHash()
            );
            notificationRepository.save(notification);
            
            // Send email if requested
            if ("EMAIL".equals(request.getNotificationType()) || "BOTH".equals(request.getNotificationType())) {
                try {
                    emailService.sendCustomEmail(
                        request.getEmail() != null ? request.getEmail() : student.getPrimaryEmail(),
                        student.getDisplayName(),
                        request.getSubject(),
                        request.getMessage()
                    );
                    logger.info("Custom email notification sent to student {}", request.getStudentId());
                } catch (Exception e) {
                    logger.error("Failed to send custom email notification to student {}: {}", request.getStudentId(), e.getMessage());
                }
            }
            
            logger.info("Custom notification sent to student {}: {}", request.getStudentId(), request.getSubject());
            
        } catch (Exception e) {
            logger.error("Failed to send custom notification to student {}: {}", request.getStudentId(), e.getMessage());
            throw new RuntimeException("Custom notification sending failed", e);
        }
    }
    
    /**
     * Get all notifications for a student
     * @param studentId The student's ID
     * @return List of notifications
     */
    public List<Notification> getNotificationsForStudent(Long studentId) {
        return notificationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }
    
    /**
     * Get unread notifications for a student
     * @param studentId The student's ID
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotificationsForStudent(Long studentId) {
        return notificationRepository.findUnreadByStudentId(studentId);
    }
    
    /**
     * Count unread notifications for a student
     * @param studentId The student's ID
     * @return Number of unread notifications
     */
    public long countUnreadNotificationsForStudent(Long studentId) {
        return notificationRepository.countUnreadByStudentId(studentId);
    }
    
    /**
     * Mark a notification as read
     * @param notificationId The notification ID
     * @param studentId The student's ID (for security)
     */
    @Transactional
    public void markNotificationAsRead(Long notificationId, Long studentId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            
            // Verify the notification belongs to the student
            if (!notification.getStudent().getStudentId().equals(studentId)) {
                throw new IllegalArgumentException("Notification does not belong to the specified student");
            }
            
            if (!notification.getIsRead()) {
                notification.setIsRead(true);
                notification.setReadAt(Instant.now());
                notificationRepository.save(notification);
                
                logger.info("Marked notification {} as read for student {}", notificationId, studentId);
            }
        } else {
            throw new IllegalArgumentException("Notification not found with ID: " + notificationId);
        }
    }
    
    /**
     * Mark all notifications as read for a student
     * @param studentId The student's ID
     */
    @Transactional
    public void markAllNotificationsAsRead(Long studentId) {
        List<Notification> unreadNotifications = notificationRepository.findUnreadByStudentId(studentId);
        
        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
            notification.setReadAt(Instant.now());
        }
        
        notificationRepository.saveAll(unreadNotifications);
        
        logger.info("Marked {} notifications as read for student {}", unreadNotifications.size(), studentId);
    }
}