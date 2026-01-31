package utils;

import models.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

public class DataManager {
    private static DataManager instance;
    private List<Doctor> doctors;
    private List<Appointment> appointments;
    private Gson gson;
    private String dataDir = "data";
    private String doctorsFile = "data/doctors.json";
    private String appointmentsFile = "data/appointments.json";

    private DataManager() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.doctors = new ArrayList<>();
        this.appointments = new ArrayList<>();
        initializeDataDirectory();
        loadData();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    private void initializeDataDirectory() {
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.err.println("Error creating data directory: " + e.getMessage());
        }
    }

    private void loadData() {
        loadDoctors();
        loadAppointments();
    }

    private void loadDoctors() {
        try {
            File file = new File(doctorsFile);
            if (file.exists()) {
                Reader reader = new FileReader(file);
                Type listType = new TypeToken<ArrayList<Doctor>>() {
                }.getType();
                doctors = gson.fromJson(reader, listType);
                if (doctors == null) {
                    doctors = new ArrayList<>();
                }
                reader.close();
                System.out.println("Loaded " + doctors.size() + " doctors");
            }
        } catch (Exception e) {
            System.err.println("Error loading doctors: " + e.getMessage());
            doctors = new ArrayList<>();
        }
    }

    private void loadAppointments() {
        try {
            File file = new File(appointmentsFile);
            if (file.exists()) {
                Reader reader = new FileReader(file);
                Type listType = new TypeToken<ArrayList<Appointment>>() {
                }.getType();
                appointments = gson.fromJson(reader, listType);
                if (appointments == null) {
                    appointments = new ArrayList<>();
                }
                reader.close();
                System.out.println("Loaded " + appointments.size() + " appointments");
            }
        } catch (Exception e) {
            System.err.println("Error loading appointments: " + e.getMessage());
            appointments = new ArrayList<>();
        }
    }

    public void saveDoctors() {
        try {
            Writer writer = new FileWriter(doctorsFile);
            gson.toJson(doctors, writer);
            writer.close();
        } catch (IOException e) {
            System.err.println("Error saving doctors: " + e.getMessage());
        }
    }

    public void saveAppointments() {
        try {
            Writer writer = new FileWriter(appointmentsFile);
            gson.toJson(appointments, writer);
            writer.close();
        } catch (IOException e) {
            System.err.println("Error saving appointments: " + e.getMessage());
        }
    }

    // Doctor operations
    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }

    public Doctor getDoctorById(String id) {
        return doctors.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
        saveDoctors();
    }

    public void updateDoctor(Doctor doctor) {
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId().equals(doctor.getId())) {
                doctors.set(i, doctor);
                saveDoctors();
                return;
            }
        }
    }

    // Appointment operations
    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    public Appointment getAppointmentById(String id) {
        return appointments.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Appointment> getAppointmentsByDoctorId(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment apt : appointments) {
            if (apt.getDoctorId().equals(doctorId) && apt.getStatus().equals("booked")) {
                result.add(apt);
            }
        }
        return result;
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);

        // Update doctor's time slot
        Doctor doctor = getDoctorById(appointment.getDoctorId());
        if (doctor != null) {
            for (TimeSlot slot : doctor.getTimeSlots()) {
                if (slot.getStartTime().equals(appointment.getStartTime()) &&
                        slot.getEndTime().equals(appointment.getEndTime())) {
                    slot.addAppointment(appointment.getId());
                    break;
                }
            }
            updateDoctor(doctor);
        }

        saveAppointments();
    }

    public void cancelAppointment(String id) {
        Appointment appointment = getAppointmentById(id);
        if (appointment != null) {
            appointment.setStatus("cancelled");

            // Update doctor's time slot
            Doctor doctor = getDoctorById(appointment.getDoctorId());
            if (doctor != null) {
                for (TimeSlot slot : doctor.getTimeSlots()) {
                    if (slot.getStartTime().equals(appointment.getStartTime()) &&
                            slot.getEndTime().equals(appointment.getEndTime())) {
                        slot.removeAppointment(appointment.getId());
                        break;
                    }
                }
                updateDoctor(doctor);
            }

            saveAppointments();
        }
    }

    public String generateId(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000);
    }
}
