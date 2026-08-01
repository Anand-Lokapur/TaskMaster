package com.taskmaster.repository;

import com.taskmaster.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    @Query("SELECT a FROM Attachment a WHERE a.task.id = :taskId AND a.isDeleted = false")
    List<Attachment> findAttachmentsByTaskId(@Param("taskId") Long taskId);

    @Query("SELECT a FROM Attachment a WHERE a.uploadedBy.id = :userId AND a.isDeleted = false")
    List<Attachment> findAttachmentsByUserId(@Param("userId") Long userId);
}
