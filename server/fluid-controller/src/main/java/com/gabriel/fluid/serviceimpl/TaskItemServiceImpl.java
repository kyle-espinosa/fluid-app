package com.gabriel.fluid.serviceimpl;

import com.gabriel.fluid.entity.HabitEntity;
import com.gabriel.fluid.entity.HabitLogEntity;
import com.gabriel.fluid.entity.ScheduleEntity;
import com.gabriel.fluid.entity.TaskItemEntity;
import com.gabriel.fluid.model.TaskItem;
import com.gabriel.fluid.repository.HabitLogRepository;
import com.gabriel.fluid.repository.HabitRepository;
import com.gabriel.fluid.repository.ScheduleRepository;
import com.gabriel.fluid.repository.TaskItemRepository;
import com.gabriel.fluid.service.TaskItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskItemServiceImpl implements TaskItemService {

    @Autowired
    private TaskItemRepository repository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private HabitLogRepository habitLogRepository;

    @Override
    public List<TaskItem> getAllTasks() {
        java.util.Date today = new java.util.Date();
        // fetch only today's or undated tasks
        return repository.findByDueDateOrDueDateIsNull(today).stream()
            .filter(t -> t.getDueDate() == null || isSameDay(t.getDueDate(), today))
            .map(this::mapToModel)
            .collect(Collectors.toList());
    }

    private boolean isSameDay(java.util.Date d1, java.util.Date d2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(d1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(d2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    @Override
    public TaskItem getTaskById(Integer id) {
        return repository.findById(id).map(this::mapToModel).orElse(null);
    }

    @Override
    public TaskItem createTask(TaskItem task) {
        // Prevent exact replication (Name + Due Date)
        if (task.getDueDate() != null && repository.findByNameAndDueDate(task.getName(), task.getDueDate()).isPresent()) {
            throw new RuntimeException("Task with this name already exists for this date.");
        }

        // Check for Time Slot Overlap
        if (task.getDueDate() != null && task.getStartTime() != null) {
            List<TaskItemEntity> existingTasks = repository.findByDueDate(task.getDueDate());
            LocalTime newStart = task.getStartTime();
            LocalTime newEnd = newStart.plusMinutes(task.getDuration());

            for (TaskItemEntity existing : existingTasks) {
                if (existing.getStartTime() != null) {
                    LocalTime exStart = existing.getStartTime();
                    LocalTime exEnd = exStart.plusMinutes(existing.getDuration());

                    if (newStart.isBefore(exEnd) && newEnd.isAfter(exStart)) {
                        throw new RuntimeException("Time slot overlaps with existing task: " + existing.getName());
                    }
                }
            }

            // Check against Work/School schedule
            Calendar cal = Calendar.getInstance();
            cal.setTime(task.getDueDate());
            String dayOfWeek = java.time.format.DateTimeFormatter.ofPattern("EEEE").format(
                java.time.LocalDate.of(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
            ).toUpperCase();
            
            List<ScheduleEntity> schedules = scheduleRepository.findByDayOfWeek(dayOfWeek);
            for (ScheduleEntity schedule : schedules) {
                if (newStart.isBefore(schedule.getEndTime()) && newEnd.isAfter(schedule.getStartTime())) {
                    throw new RuntimeException("Time slot overlaps with schedule: " + schedule.getName());
                }
            }
        }

        TaskItemEntity entity = mapToEntity(task);
        return mapToModel(repository.save(entity));
    }

    @Override
    public TaskItem updateTask(TaskItem task) {
        return repository.findById(task.getId()).map(existingEntity -> {
            boolean wasCompleted = existingEntity.isCompleted();
            TaskItemEntity updatedEntity = mapToEntity(task);
            TaskItemEntity saved = repository.save(updatedEntity);
            
            // Auto-track Habit if just completed
            if (!wasCompleted && saved.isCompleted()) {
                habitRepository.findByName(saved.getName()).ifPresent(habit -> {
                    java.util.Date now = new java.util.Date();
                    HabitLogEntity log = new HabitLogEntity(habit, now);
                    habitLogRepository.save(log);

                    habit.setTotalCompletions(habit.getTotalCompletions() + 1);
                    habit.setLastCompletedDate(now);
                    habit.setCompleted(true);
                    habitRepository.save(habit);
                });
            }
            
            return mapToModel(saved);
        }).orElse(null);
    }

    @Override
    public void deleteTask(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public TaskItem recommendTask(int availableTimeInMinutes) {
        // Check if user is currently in a scheduled commitment
        LocalTime nowTime = LocalTime.now();
        String dayOfWeek = java.time.LocalDate.now().getDayOfWeek().name();
        List<ScheduleEntity> todaySchedules = scheduleRepository.findByDayOfWeek(dayOfWeek);
        
        for (ScheduleEntity schedule : todaySchedules) {
            if (!schedule.isCompleted() && nowTime.isAfter(schedule.getStartTime()) && nowTime.isBefore(schedule.getEndTime())) {
                return null;
            }
        }

        List<TaskItemEntity> allEntities = repository.findAll();
        TaskItemEntity bestEntity = null;
        double maxScore = -1.0;
        String bestReason = "";

        long now = System.currentTimeMillis();

        // Get habits to check habit need
        List<HabitEntity> habits = habitRepository.findAll();

        for (TaskItemEntity entity : allEntities) {
            if (entity.isCompleted()) continue;
            
            if (availableTimeInMinutes > 0 && entity.getDuration() > availableTimeInMinutes) continue;

            // Eisenhower Matrix Priority (50%)
            double priorityScore = 0.0;
            String priorityReason = "";
            switch (entity.getPriorityQuadrant()) {
                case 1: // Urgent & Important
                    priorityScore = 10.0;
                    priorityReason = "High priority: Urgent and Important.";
                    break;
                case 2: // Not Urgent & Important
                    priorityScore = 8.5;
                    priorityReason = "Strategic focus: Important for long-term growth.";
                    break;
                case 3: // Urgent & Not Important
                    priorityScore = 5.0;
                    priorityReason = "Time-sensitive but lower impact.";
                    break;
                case 4: // Not Urgent & Not Important
                    priorityScore = 2.0;
                    priorityReason = "Low priority task.";
                    break;
                default:
                    priorityScore = 5.0;
            }

            // Urgency (20%) - additional boost for deadlines
            double urgency = 5.0; 
            if (entity.getDueDate() != null) {
                long diff = entity.getDueDate().getTime() - now;
                long days = diff / (1000 * 60 * 60 * 24);
                if (days <= 0) { urgency = 10.0; }
                else if (days == 1) { urgency = 8.0; }
            }

            // Habit Need (20%)
            double habitNeed = 2.0;
            String habitReason = "";
            if (entity.isRecurring()) {
                HabitEntity relatedHabit = habits.stream()
                    .filter(h -> h.getName().equalsIgnoreCase(entity.getName()))
                    .findFirst().orElse(null);
                
                if (relatedHabit != null) {
                    habitNeed = 8.0; 
                    habitReason = "Keep your habit streak alive.";
                }
            }
            
            // User Preference (10%)
            double preference = entity.getUserPreference();

            // Formula - (Priority * 0.5) + (Urgency * 0.2) + (Habit Need * 0.2) + (Preference * 0.1)
            double score = (priorityScore * 0.5) + (urgency * 0.2) + (habitNeed * 0.2) + (preference * 0.1);
            
            // Bonus for Need types
            if ("NEED".equalsIgnoreCase(entity.getTaskType())) {
                score *= 1.2;
            }

            if (score > maxScore) {
                maxScore = score;
                bestEntity = entity;
                bestReason = priorityReason + " " + habitReason;
            }
        }

        if (bestEntity != null) {
            TaskItem model = mapToModel(bestEntity);
            model.setRecommendationReason(bestReason.trim());
            return model;
        }
        return null;
    }

    @Override
    public void acceptRecommendation(Integer id) {
        repository.findById(id).ifPresent(entity -> {
            entity.setUserPreference(Math.min(10.0, entity.getUserPreference() + 1.0));
            repository.save(entity);
        });
    }

    @Override
    public void ignoreRecommendation(Integer id) {
        repository.findById(id).ifPresent(entity -> {
            entity.setUserPreference(Math.max(1.0, entity.getUserPreference() - 1.0));
            repository.save(entity);
        });
    }

    private TaskItem mapToModel(TaskItemEntity entity) {
        return new TaskItem(
            entity.getId(), 
            entity.getName(), 
            entity.getDueDate(), 
            entity.getStartTime(),
            entity.isRecurring(), 
            entity.isCompleted(), 
            entity.getTag(),
            entity.getTaskType(),
            entity.getPriorityQuadrant(),
            entity.getDuration(),
            entity.getUserPreference(),
            null
        );
    }

    private TaskItemEntity mapToEntity(TaskItem task) {
        TaskItemEntity entity = new TaskItemEntity();
        entity.setId(task.getId());
        entity.setName(task.getName());
        entity.setDueDate(task.getDueDate());
        entity.setStartTime(task.getStartTime());
        entity.setRecurring(task.isRecurring());
        entity.setCompleted(task.isCompleted());
        entity.setTag(task.getTag());
        entity.setTaskType(task.getTaskType());
        entity.setPriorityQuadrant(task.getPriorityQuadrant());
        entity.setDuration(task.getDuration());
        entity.setUserPreference(task.getUserPreference() > 0 ? task.getUserPreference() : 5.0);
        return entity;
    }
}
