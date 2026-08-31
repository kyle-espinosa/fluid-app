package com.gabriel.fluid.serviceimpl;

import com.gabriel.fluid.entity.ScheduleEntity;
import com.gabriel.fluid.model.Schedule;
import com.gabriel.fluid.repository.ScheduleRepository;
import com.gabriel.fluid.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleRepository repository;

    @Override
    public List<Schedule> getAllSchedules() {
        String dayOfWeek = java.time.LocalDate.now().getDayOfWeek().name();
        return repository.findByDayOfWeek(dayOfWeek).stream().map(this::mapToModel).collect(Collectors.toList());
    }

    @Override
    public Schedule createSchedule(Schedule schedule) {
        // check if a commitment with same name, day, and time already exists
        List<ScheduleEntity> existing = repository.findByDayOfWeek(schedule.getDayOfWeek());
        for (ScheduleEntity e : existing) {
            if (e.getName().equalsIgnoreCase(schedule.getName()) && 
                e.getStartTime().equals(schedule.getStartTime()) && 
                e.getEndTime().equals(schedule.getEndTime())) {
                throw new RuntimeException("Commitment already exists for this time slot.");
            }
        }
        return mapToModel(repository.save(mapToEntity(schedule)));
    }

    @Override
    public Schedule updateSchedule(Schedule schedule) {
        return repository.findById(schedule.getId()).map(existing -> {
            existing.setName(schedule.getName());
            existing.setStartTime(schedule.getStartTime());
            existing.setEndTime(schedule.getEndTime());
            existing.setDayOfWeek(schedule.getDayOfWeek());
            existing.setCompleted(schedule.isCompleted());
            return mapToModel(repository.save(existing));
        }).orElse(null);
    }

    @Override
    public void deleteSchedule(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public Schedule toggleScheduleCompletion(Integer id) {
        return repository.findById(id).map(existing -> {
            existing.setCompleted(!existing.isCompleted());
            return mapToModel(repository.save(existing));
        }).orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    private Schedule mapToModel(ScheduleEntity entity) {
        return new Schedule(entity.getId(), entity.getName(), entity.getStartTime(), entity.getEndTime(), entity.getDayOfWeek(), entity.isCompleted());
    }

    private ScheduleEntity mapToEntity(Schedule schedule) {
        ScheduleEntity entity = new ScheduleEntity();
        entity.setId(schedule.getId());
        entity.setName(schedule.getName());
        entity.setStartTime(schedule.getStartTime());
        entity.setEndTime(schedule.getEndTime());
        entity.setDayOfWeek(schedule.getDayOfWeek());
        entity.setCompleted(schedule.isCompleted());
        return entity;
    }
}
