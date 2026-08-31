package com.gabriel.fluid.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "task_items")
public class TaskItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String name;
    
    @Temporal(TemporalType.DATE)
    private Date dueDate;
    
    private java.time.LocalTime startTime;

    private boolean recurring;
    private boolean completed;
    private String tag;
    private String taskType; // NEED or WANT
    private int priorityQuadrant;
    private int duration;    // minutes
    private double userPreference = 5.0; // 1-10 for adaptive learning

    public TaskItemEntity() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public java.time.LocalTime getStartTime() { return startTime; }
    public void setStartTime(java.time.LocalTime startTime) { this.startTime = startTime; }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public int getPriorityQuadrant() { return priorityQuadrant; }
    public void setPriorityQuadrant(int priorityQuadrant) { this.priorityQuadrant = priorityQuadrant; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public double getUserPreference() { return userPreference; }
    public void setUserPreference(double userPreference) { this.userPreference = userPreference; }
}
