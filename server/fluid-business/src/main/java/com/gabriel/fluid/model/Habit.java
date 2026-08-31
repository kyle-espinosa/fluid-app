package com.gabriel.fluid.model;

import java.util.Date;

public class Habit {
    private Integer id;
    private String name;
    private int frequencyPerWeek;
    private int totalCompletions;
    private Date lastCompletedDate;
    private String category;
    private boolean completed;
    private int remainingThisWeek;
    private java.util.List<Date> completionLogs;

    public Habit() {}

    public Habit(Integer id, String name, int frequencyPerWeek, int totalCompletions, Date lastCompletedDate, String category, boolean completed, int remainingThisWeek, java.util.List<Date> completionLogs) {
        this.id = id;
        this.name = name;
        this.frequencyPerWeek = frequencyPerWeek;
        this.totalCompletions = totalCompletions;
        this.lastCompletedDate = lastCompletedDate;
        this.category = category;
        this.completed = completed;
        this.remainingThisWeek = remainingThisWeek;
        this.completionLogs = completionLogs;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getFrequencyPerWeek() { return frequencyPerWeek; }
    public void setFrequencyPerWeek(int frequencyPerWeek) { this.frequencyPerWeek = frequencyPerWeek; }

    public int getTotalCompletions() { return totalCompletions; }
    public void setTotalCompletions(int totalCompletions) { this.totalCompletions = totalCompletions; }

    public Date getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(Date lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getRemainingThisWeek() { return remainingThisWeek; }
    public void setRemainingThisWeek(int remainingThisWeek) { this.remainingThisWeek = remainingThisWeek; }

    public java.util.List<Date> getCompletionLogs() { return completionLogs; }
    public void setCompletionLogs(java.util.List<Date> completionLogs) { this.completionLogs = completionLogs; }
}
