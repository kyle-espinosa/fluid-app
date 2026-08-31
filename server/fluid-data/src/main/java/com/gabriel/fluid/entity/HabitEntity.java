package com.gabriel.fluid.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "habits")
public class HabitEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String name;
    private int frequencyPerWeek;
    private int totalCompletions;
    private Date lastCompletedDate;
    private String category;
    private boolean completed;

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<HabitLogEntity> logs = new java.util.ArrayList<>();

    public HabitEntity() {}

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

    public java.util.List<HabitLogEntity> getLogs() { return logs; }
    public void setLogs(java.util.List<HabitLogEntity> logs) { this.logs = logs; }
}
