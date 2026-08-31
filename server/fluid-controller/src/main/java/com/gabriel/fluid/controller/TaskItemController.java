package com.gabriel.fluid.controller;

import com.gabriel.fluid.model.TaskItem;
import com.gabriel.fluid.service.TaskItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskItemController {

    @Autowired
    private TaskItemService taskService;

    @GetMapping
    public List<TaskItem> getAllTasks() {
        return taskService.getAllTasks();
    }

    @PostMapping
    public TaskItem createTask(@RequestBody TaskItem task) {
        return taskService.createTask(task);
    }

    @PutMapping("/{id}")
    public TaskItem updateTask(@PathVariable Integer id, @RequestBody TaskItem task) {
        task.setId(id);
        return taskService.updateTask(task);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Integer id) {
        taskService.deleteTask(id);
    }

    @GetMapping("/recommend")
    public TaskItem recommendTask(@RequestParam(defaultValue = "0") int availableTime) {
        return taskService.recommendTask(availableTime);
    }

    @PostMapping("/recommend/accept/{id}")
    public void acceptRecommendation(@PathVariable Integer id) {
        taskService.acceptRecommendation(id);
    }

    @PostMapping("/recommend/ignore/{id}")
    public void ignoreRecommendation(@PathVariable Integer id) {
        taskService.ignoreRecommendation(id);
    }
}
