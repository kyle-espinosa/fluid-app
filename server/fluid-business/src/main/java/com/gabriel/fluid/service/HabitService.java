package com.gabriel.fluid.service;

import com.gabriel.fluid.model.Habit;
import java.util.List;

public interface HabitService {
    List<Habit> getAllHabits();
    Habit createHabit(Habit habit);
    Habit trackHabit(Integer id);
    Habit updateHabit(Habit habit);
    void deleteHabit(Integer id);
}
