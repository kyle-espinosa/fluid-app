package com.gabriel.fluid.repository;

import com.gabriel.fluid.entity.HabitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Integer> {
    Optional<HabitEntity> findByName(String name);
}
