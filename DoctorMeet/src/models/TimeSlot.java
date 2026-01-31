package models;

import java.util.*;

public class TimeSlot {
    private String startTime;
    private String endTime;
    private int maxPatients;
    private int currentPatients;
    private List<String> appointmentIds;

    public TimeSlot() {
        this.appointmentIds = new ArrayList<>();
        this.currentPatients = 0;
    }

    public TimeSlot(String startTime, String endTime, int maxPatients) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxPatients = maxPatients;
        this.currentPatients = 0;
        this.appointmentIds = new ArrayList<>();
    }

    // Getters and Setters
    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getMaxPatients() {
        return maxPatients;
    }

    public void setMaxPatients(int maxPatients) {
        this.maxPatients = maxPatients;
    }

    public int getCurrentPatients() {
        return currentPatients;
    }

    public void setCurrentPatients(int currentPatients) {
        this.currentPatients = currentPatients;
    }

    public List<String> getAppointmentIds() {
        return appointmentIds;
    }

    public void setAppointmentIds(List<String> appointmentIds) {
        this.appointmentIds = appointmentIds;
    }

    public void addAppointment(String appointmentId) {
        this.appointmentIds.add(appointmentId);
        this.currentPatients = this.appointmentIds.size();
    }

    public void removeAppointment(String appointmentId) {
        this.appointmentIds.remove(appointmentId);
        this.currentPatients = this.appointmentIds.size();
    }

    public boolean isFull() {
        return currentPatients >= maxPatients;
    }

    public boolean isAvailable() {
        return currentPatients < maxPatients;
    }
}
