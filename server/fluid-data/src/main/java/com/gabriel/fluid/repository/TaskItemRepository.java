package com.gabriel.fluid.repository;

import com.gabriel.fluid.entity.TaskItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskItemRepository extends JpaRepository<TaskItemEntity, Integer> {
    Optional<TaskItemEntity> findByNameAndDueDate(String name, Date dueDate);
    List<TaskItemEntity> findByDueDate(Date dueDate);
    List<TaskItemEntity> findByDueDateOrDueDateIsNull(Date dueDate);
}
