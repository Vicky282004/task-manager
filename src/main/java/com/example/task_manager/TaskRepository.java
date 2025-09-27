package com.example.task_manager;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t WHERE " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:priority IS NULL OR t.priority = :priority) AND " +
            "(:dueDate IS NULL OR t.dueDate = :dueDate)")
    List<Task> findByFilters(@Param("status") Integer status,
                             @Param("priority") Integer priority,
                             @Param("dueDate") LocalDate dueDate);

    @Query("SELECT t.assignedUser.userId, COUNT(t) FROM Task t GROUP BY t.assignedUser.userId")
    List<Object[]> countTasksByUser();

    @Query("SELECT t.status, COUNT(t) FROM Task t GROUP BY t.status")
    List<Object[]> countTasksByStatus();
}
