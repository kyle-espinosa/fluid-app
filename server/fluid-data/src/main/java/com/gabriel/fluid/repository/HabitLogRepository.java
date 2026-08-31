package com.gabriel.fluid.repository;

import com.gabriel.fluid.entity.HabitEntity;
import com.gabriel.fluid.entity.HabitLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLogEntity, Integer> {
    List<HabitLogEntity> findByHabitAndCompletionDateBetween(HabitEntity habit, Date start, Date end);
    boolean existsByHabitAndCompletionDateBetween(HabitEntity habit, Date start, Date end);
}
