package com.gabriel.fluid.service;

import com.gabriel.fluid.model.Schedule;
import java.util.List;

public interface ScheduleService {
    List<Schedule> getAllSchedules();
    Schedule createSchedule(Schedule schedule);
    void deleteSchedule(Integer id);
    Schedule updateSchedule(Schedule schedule);
    Schedule toggleScheduleCompletion(Integer id);
}
