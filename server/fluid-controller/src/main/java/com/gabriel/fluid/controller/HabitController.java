package com.gabriel.fluid.controller;

import com.gabriel.fluid.model.Habit;
import com.gabriel.fluid.service.HabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/habits")
@CrossOrigin(origins = "*")
public class HabitController {

    @Autowired
    private HabitService service;

    @GetMapping
    public List<Habit> getAll() {
        return service.getAllHabits();
    }

    @PostMapping
    public Habit create(@RequestBody Habit habit) {
        return service.createHabit(habit);
    }

    @PostMapping("/{id}/track")
    public Habit track(@PathVariable Integer id) {
        return service.trackHabit(id);
    }

    @PutMapping("/{id}")
    public Habit update(@PathVariable Integer id, @RequestBody Habit habit) {
        habit.setId(id);
        return service.updateHabit(habit);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.deleteHabit(id);
    }
}
