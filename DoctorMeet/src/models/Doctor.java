package models;

import java.util.*;

public class Doctor {
    private String id;
    private String name;
    private String specialization;
    private List<TimeSlot> timeSlots;

    public Doctor() {
        this.timeSlots = new ArrayList<>();
    }

    public Doctor(String id, String name, String specialization) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.timeSlots = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public List<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlot> timeSlots) {
        this.timeSlots = timeSlots;
    }

    public void addTimeSlot(TimeSlot timeSlot) {
        this.timeSlots.add(timeSlot);
    }

    public boolean isFree() {
        for (TimeSlot slot : timeSlots) {
            if (slot.getCurrentPatients() < slot.getMaxPatients()) {
                return true;
            }
        }
        return false;
    }
}
