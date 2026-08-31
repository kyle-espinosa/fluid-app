package com.gabriel.fluid.service;

import com.gabriel.fluid.model.TaskItem;
import java.util.List;

public interface TaskItemService {
    List<TaskItem> getAllTasks();
    TaskItem getTaskById(Integer id);
    TaskItem createTask(TaskItem task);
    TaskItem updateTask(TaskItem task);
    void deleteTask(Integer id);
    TaskItem recommendTask(int availableTimeInMinutes);
    void acceptRecommendation(Integer id);
    void ignoreRecommendation(Integer id);
}
