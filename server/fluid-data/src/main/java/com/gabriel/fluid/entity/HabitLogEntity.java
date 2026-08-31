package com.gabriel.fluid.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "habit_logs")
public class HabitLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "habit_id")
    private HabitEntity habit;
    
    private Date completionDate;

    public HabitLogEntity() {}

    public HabitLogEntity(HabitEntity habit, Date completionDate) {
        this.habit = habit;
        this.completionDate = completionDate;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public HabitEntity getHabit() { return habit; }
    public void setHabit(HabitEntity habit) { this.habit = habit; }

    public Date getCompletionDate() { return completionDate; }
    public void setCompletionDate(Date completionDate) { this.completionDate = completionDate; }
}
