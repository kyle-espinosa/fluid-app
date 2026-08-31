package com.gabriel.fluid.model;

import java.util.Date;

public class TaskItem {
    private Integer id;
    private String name;
    private Date dueDate;
    private java.time.LocalTime startTime;
    private boolean recurring;
    private boolean completed;
    private String tag;
    private String taskType;
    private int priorityQuadrant;
    private int duration;
    private double userPreference;
    private String recommendationReason;

    public TaskItem() {}

    public TaskItem(Integer id, String name, Date dueDate, java.time.LocalTime startTime, boolean recurring, boolean completed, String tag, String taskType, int priorityQuadrant, int duration, double userPreference, String recommendationReason) {
        this.id = id;
        this.name = name;
        this.dueDate = dueDate;
        this.startTime = startTime;
        this.recurring = recurring;
        this.completed = completed;
        this.tag = tag;
        this.taskType = taskType;
        this.priorityQuadrant = priorityQuadrant;
        this.duration = duration;
        this.userPreference = userPreference;
        this.recommendationReason = recommendationReason;
    }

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

    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
}
