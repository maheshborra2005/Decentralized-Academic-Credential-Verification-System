package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Notification entity
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Find all notifications for a specific student
     * @param studentId The student's ID
     * @return List of notifications ordered by creation date (newest first)
     */
    @Query("SELECT n FROM Notification n WHERE n.student.studentId = :studentId ORDER BY n.createdAt DESC")
    List<Notification> findByStudentIdOrderByCreatedAtDesc(@Param("studentId") Long studentId);
    
    /**
     * Find unread notifications for a specific student
     * @param studentId The student's ID
     * @return List of unread notifications ordered by creation date (newest first)
     */
    @Query("SELECT n FROM Notification n WHERE n.student.studentId = :studentId AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Count unread notifications for a specific student
     * @param studentId The student's ID
     * @return Number of unread notifications
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.student.studentId = :studentId AND n.isRead = false")
    long countUnreadByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Find notifications by credential hash
     * @param credentialHash The credential hash
     * @return List of notifications related to the credential
     */
    List<Notification> findByCredentialHash(String credentialHash);
}