package handlers;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import models.*;
import utils.DataManager;
import java.io.*;
import java.util.*;

public class NotificationHandler implements HttpHandler {
    private Gson gson;
    private DataManager dataManager;

    public NotificationHandler() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.dataManager = DataManager.getInstance();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if (method.equals("OPTIONS")) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        try {
            if (method.equals("GET")) {
                if (path.equals("/api/notifications/available")) {
                    handleAvailableDoctors(exchange);
                } else if (path.matches("/api/doctors/.+/status")) {
                    handleDoctorStatus(exchange, path);
                } else {
                    sendResponse(exchange, 404, "{\"error\": \"Not found\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleAvailableDoctors(HttpExchange exchange) throws IOException {
        List<Doctor> allDoctors = dataManager.getAllDoctors();
        List<Map<String, Object>> notifications = new ArrayList<>();

        for (Doctor doctor : allDoctors) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("doctorId", doctor.getId());
            notification.put("doctorName", doctor.getName());
            notification.put("specialization", doctor.getSpecialization());

            List<Map<String, Object>> availableSlots = new ArrayList<>();
            List<Map<String, Object>> busySlots = new ArrayList<>();

            for (TimeSlot slot : doctor.getTimeSlots()) {
                Map<String, Object> slotInfo = new HashMap<>();
                slotInfo.put("startTime", slot.getStartTime());
                slotInfo.put("endTime", slot.getEndTime());
                slotInfo.put("currentPatients", slot.getCurrentPatients());
                slotInfo.put("maxPatients", slot.getMaxPatients());

                if (slot.isAvailable()) {
                    availableSlots.add(slotInfo);
                } else {
                    busySlots.add(slotInfo);
                }
            }

            notification.put("availableSlots", availableSlots);
            notification.put("busySlots", busySlots);
            notification.put("isFree", doctor.isFree());

            notifications.add(notification);
        }

        String response = gson.toJson(notifications);
        sendResponse(exchange, 200, response);
    }

    private void handleDoctorStatus(HttpExchange exchange, String path) throws IOException {
        // Extract doctor ID from path: /api/doctors/{id}/status
        String[] parts = path.split("/");
        if (parts.length >= 4) {
            String doctorId = parts[3];
            Doctor doctor = dataManager.getDoctorById(doctorId);

            if (doctor != null) {
                Map<String, Object> status = new HashMap<>();
                status.put("doctorId", doctor.getId());
                status.put("doctorName", doctor.getName());
                status.put("specialization", doctor.getSpecialization());
                status.put("isFree", doctor.isFree());

                List<Map<String, Object>> slots = new ArrayList<>();
                for (TimeSlot slot : doctor.getTimeSlots()) {
                    Map<String, Object> slotInfo = new HashMap<>();
                    slotInfo.put("startTime", slot.getStartTime());
                    slotInfo.put("endTime", slot.getEndTime());
                    slotInfo.put("currentPatients", slot.getCurrentPatients());
                    slotInfo.put("maxPatients", slot.getMaxPatients());
                    slotInfo.put("isAvailable", slot.isAvailable());
                    slots.add(slotInfo);
                }
                status.put("timeSlots", slots);

                String response = gson.toJson(status);
                sendResponse(exchange, 200, response);
            } else {
                sendResponse(exchange, 404, "{\"error\": \"Doctor not found\"}");
            }
        } else {
            sendResponse(exchange, 400, "{\"error\": \"Invalid request\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
