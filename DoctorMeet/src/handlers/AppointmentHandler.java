package handlers;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import models.*;
import utils.DataManager;
import java.io.*;
import java.util.*;

public class AppointmentHandler implements HttpHandler {
    private Gson gson;
    private DataManager dataManager;

    public AppointmentHandler() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.dataManager = DataManager.getInstance();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if (method.equals("OPTIONS")) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        try {
            if (method.equals("GET")) {
                handleGet(exchange);
            } else if (method.equals("POST")) {
                handlePost(exchange);
            } else if (method.equals("DELETE")) {
                handleDelete(exchange, path);
            } else {
                sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        List<Appointment> appointments = dataManager.getAllAppointments();
        String response = gson.toJson(appointments);
        sendResponse(exchange, 200, response);
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        // Read request body
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
        BufferedReader br = new BufferedReader(isr);
        StringBuilder requestBody = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            requestBody.append(line);
        }

        // Parse appointment data
        Appointment appointment = gson.fromJson(requestBody.toString(), Appointment.class);

        // Validate doctor exists
        Doctor doctor = dataManager.getDoctorById(appointment.getDoctorId());
        if (doctor == null) {
            sendResponse(exchange, 404, "{\"error\": \"Doctor not found\"}");
            return;
        }

        // Find the time slot and check availability
        boolean slotFound = false;
        boolean slotAvailable = false;
        for (TimeSlot slot : doctor.getTimeSlots()) {
            if (slot.getStartTime().equals(appointment.getStartTime()) &&
                    slot.getEndTime().equals(appointment.getEndTime())) {
                slotFound = true;
                if (!slot.isFull()) {
                    slotAvailable = true;
                }
                break;
            }
        }

        if (!slotFound) {
            sendResponse(exchange, 404, "{\"error\": \"Time slot not found\"}");
            return;
        }

        if (!slotAvailable) {
            sendResponse(exchange, 409, "{\"error\": \"Time slot is full\"}");
            return;
        }

        // Generate ID and add appointment
        if (appointment.getId() == null || appointment.getId().isEmpty()) {
            appointment.setId(dataManager.generateId("APT"));
        }

        dataManager.addAppointment(appointment);

        // Send response
        String response = gson.toJson(appointment);
        sendResponse(exchange, 201, response);
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        if (path.startsWith("/api/appointments/")) {
            String id = path.substring("/api/appointments/".length());
            Appointment appointment = dataManager.getAppointmentById(id);

            if (appointment != null) {
                dataManager.cancelAppointment(id);
                sendResponse(exchange, 200, "{\"message\": \"Appointment cancelled successfully\"}");
            } else {
                sendResponse(exchange, 404, "{\"error\": \"Appointment not found\"}");
            }
        } else {
            sendResponse(exchange, 404, "{\"error\": \"Not found\"}");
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
