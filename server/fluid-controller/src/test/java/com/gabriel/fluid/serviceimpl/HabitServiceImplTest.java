package com.gabriel.fluid.serviceimpl;

import com.gabriel.fluid.entity.HabitEntity;
import com.gabriel.fluid.entity.HabitLogEntity;
import com.gabriel.fluid.model.Habit;
import com.gabriel.fluid.repository.HabitLogRepository;
import com.gabriel.fluid.repository.HabitRepository;
import com.gabriel.fluid.repository.TaskItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class HabitServiceImplTest {

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private HabitLogRepository habitLogRepository;

    @Mock
    private TaskItemRepository taskItemRepository;

    @InjectMocks
    private HabitServiceImpl habitService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testMapToModelCalculatesRemainingCorrectly() {
        // Setup Habit Entity
        HabitEntity entity = new HabitEntity();
        entity.setId(1);
        entity.setName("Test Habit");
        entity.setFrequencyPerWeek(5);
        entity.setLogs(new ArrayList<>());

        // Mock week logs (3 logs this week)
        List<HabitLogEntity> weekLogs = new ArrayList<>();
        weekLogs.add(new HabitLogEntity());
        weekLogs.add(new HabitLogEntity());
        weekLogs.add(new HabitLogEntity());

        when(habitLogRepository.findByHabitAndCompletionDateBetween(eq(entity), any(Date.class), any(Date.class)))
                .thenReturn(weekLogs);

        // Mock today's completion (false)
        when(habitLogRepository.existsByHabitAndCompletionDateBetween(eq(entity), any(Date.class), any(Date.class)))
                .thenReturn(false);

        // Act
        when(habitRepository.findAll()).thenReturn(List.of(entity));
        List<Habit> results = habitService.getAllHabits();

        // Assert
        assertEquals(1, results.size());
        Habit habit = results.get(0);
        assertEquals(2, habit.getRemainingThisWeek()); // 5 - 3 = 2
        assertFalse(habit.isCompleted());
    }

    @Test
    void testMapToModelCalculatesCompletedToday() {
        // Setup Habit Entity
        HabitEntity entity = new HabitEntity();
        entity.setId(1);
        entity.setName("Test Habit");
        entity.setFrequencyPerWeek(1);
        entity.setLogs(new ArrayList<>());

        // Mock today's completion (true)
        when(habitLogRepository.existsByHabitAndCompletionDateBetween(eq(entity), any(Date.class), any(Date.class)))
                .thenReturn(true);

        // Mock week logs (1 log this week)
        when(habitLogRepository.findByHabitAndCompletionDateBetween(eq(entity), any(Date.class), any(Date.class)))
                .thenReturn(List.of(new HabitLogEntity()));

        // Act
        when(habitRepository.findAll()).thenReturn(List.of(entity));
        List<Habit> results = habitService.getAllHabits();

        // Assert
        Habit habit = results.get(0);
        assertTrue(habit.isCompleted());
        assertEquals(0, habit.getRemainingThisWeek());
    }
}
