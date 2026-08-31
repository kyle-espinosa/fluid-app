package com.gabriel.fluid.serviceimpl;

import com.gabriel.fluid.entity.HabitEntity;
import com.gabriel.fluid.entity.HabitLogEntity;
import com.gabriel.fluid.entity.TaskItemEntity;
import com.gabriel.fluid.model.Habit;
import com.gabriel.fluid.repository.HabitLogRepository;
import com.gabriel.fluid.repository.HabitRepository;
import com.gabriel.fluid.repository.TaskItemRepository;
import com.gabriel.fluid.service.HabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HabitServiceImpl implements HabitService {

    @Autowired
    private HabitRepository repository;

    @Autowired
    private TaskItemRepository taskItemRepository;

    @Autowired
    private HabitLogRepository habitLogRepository;

    @Override
    public List<Habit> getAllHabits() {
        return repository.findAll().stream().map(this::mapToModel).collect(Collectors.toList());
    }

    @Override
    public Habit createHabit(Habit habit) {
        if (repository.findByName(habit.getName()).isPresent()) {
            return null; // Prevent replication
        }
        HabitEntity savedHabit = repository.save(mapToEntity(habit));

        // Automatically add to backlog + Create a recurring task for this habit
        TaskItemEntity task = new TaskItemEntity();
        task.setName(savedHabit.getName());
        task.setRecurring(true);
        task.setCompleted(false);
        task.setTaskType("NEED");
        task.setPriorityQuadrant(2);
        task.setDuration(30);
        task.setDueDate(new Date());
        taskItemRepository.save(task);

        return mapToModel(savedHabit);
    }

    @Override
    public Habit trackHabit(Integer id) {
        HabitEntity entity = repository.findById(id).orElseThrow();
        Date now = new Date();

        // Add log
        HabitLogEntity log = new HabitLogEntity(entity, now);
        habitLogRepository.save(log);

        entity.setTotalCompletions(entity.getTotalCompletions() + 1);
        entity.setLastCompletedDate(now);
        entity.setCompleted(true);

        return mapToModel(repository.save(entity));
    }

    @Override
    public Habit updateHabit(Habit habit) {
        return repository.findById(habit.getId()).map(existing -> {
            existing.setName(habit.getName());
            existing.setFrequencyPerWeek(habit.getFrequencyPerWeek());
            existing.setCategory(habit.getCategory());
            // Completed status is dynamic, but we might want to allow manual reset or similar?
            // For now, just update the basic fields.
            return mapToModel(repository.save(existing));
        }).orElseThrow(() -> new RuntimeException("Habit not found"));
    }

    @Override
    public void deleteHabit(Integer id) {
        repository.deleteById(id);
    }

    private Habit mapToModel(HabitEntity entity) {
        Calendar cal = Calendar.getInstance();
        
        // Start of today
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfToday = cal.getTime();
        
        // End of today
        cal.add(Calendar.DAY_OF_YEAR, 1);
        Date endOfToday = cal.getTime();
        
        // Reset to today for week calculation
        cal.add(Calendar.DAY_OF_YEAR, -1);
        
        // Start of week
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        Date startOfWeek = cal.getTime();
        
        // End of week
        cal.add(Calendar.DAY_OF_YEAR, 7);
        Date endOfWeek = cal.getTime();

        List<HabitLogEntity> weekLogs = habitLogRepository.findByHabitAndCompletionDateBetween(entity, startOfWeek, endOfWeek);
        int completionsThisWeek = weekLogs.size();
        int remaining = Math.max(0, entity.getFrequencyPerWeek() - completionsThisWeek);

        boolean completedToday = habitLogRepository.existsByHabitAndCompletionDateBetween(entity, startOfToday, endOfToday);

        List<Date> allLogs = entity.getLogs().stream()
            .map(HabitLogEntity::getCompletionDate)
            .collect(Collectors.toList());

        return new Habit(entity.getId(), entity.getName(), entity.getFrequencyPerWeek(), entity.getTotalCompletions(), entity.getLastCompletedDate(), entity.getCategory(), completedToday, remaining, allLogs);
    }

    private HabitEntity mapToEntity(Habit habit) {
        HabitEntity entity = new HabitEntity();
        entity.setId(habit.getId());
        entity.setName(habit.getName());
        entity.setFrequencyPerWeek(habit.getFrequencyPerWeek());
        entity.setTotalCompletions(habit.getTotalCompletions());
        entity.setLastCompletedDate(habit.getLastCompletedDate());
        entity.setCategory(habit.getCategory());
        entity.setCompleted(habit.isCompleted());
        return entity;
    }
}
