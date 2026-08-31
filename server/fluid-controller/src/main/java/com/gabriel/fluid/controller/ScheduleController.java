package com.gabriel.fluid.controller;

import com.gabriel.fluid.model.Schedule;
import com.gabriel.fluid.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@CrossOrigin(origins = "*")
public class ScheduleController {

    @Autowired
    private ScheduleService service;

    @GetMapping
    public List<Schedule> getAll() {
        return service.getAllSchedules();
    }

    @PostMapping
    public Schedule create(@RequestBody Schedule schedule) {
        return service.createSchedule(schedule);
    }

    @PutMapping("/{id}")
    public Schedule update(@PathVariable Integer id, @RequestBody Schedule schedule) {
        schedule.setId(id);
        return service.updateSchedule(schedule);
    }

    @PutMapping("/{id}/toggle")
    public Schedule toggleCompletion(@PathVariable Integer id) {
        return service.toggleScheduleCompletion(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.deleteSchedule(id);
    }
}
