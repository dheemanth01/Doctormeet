package models;

public class Appointment {
    private String id;
    private String doctorId;
    private String patientName;
    private String patientContact;
    private String startTime;
    private String endTime;
    private String status; // "booked", "cancelled", "completed"

    public Appointment() {
        this.status = "booked";
    }

    public Appointment(String id, String doctorId, String patientName, String patientContact,
            String startTime, String endTime) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientName = patientName;
        this.patientContact = patientContact;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "booked";
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientContact() {
        return patientContact;
    }

    public void setPatientContact(String patientContact) {
        this.patientContact = patientContact;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
