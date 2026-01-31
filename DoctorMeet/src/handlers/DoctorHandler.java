package handlers;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import models.*;
import utils.DataManager;
import java.io.*;
import java.util.*;

public class DoctorHandler implements HttpHandler {
    private Gson gson;
    private DataManager dataManager;

    public DoctorHandler() {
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
                handleGet(exchange, path);
            } else if (method.equals("POST")) {
                handlePost(exchange);
            } else {
                sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (path.equals("/api/doctors")) {
            // Get all doctors
            List<Doctor> doctors = dataManager.getAllDoctors();
            String response = gson.toJson(doctors);
            sendResponse(exchange, 200, response);
        } else if (path.startsWith("/api/doctors/")) {
            // Get specific doctor
            String id = path.substring("/api/doctors/".length());
            if (id.contains("/")) {
                id = id.substring(0, id.indexOf("/"));
            }
            Doctor doctor = dataManager.getDoctorById(id);
            if (doctor != null) {
                String response = gson.toJson(doctor);
                sendResponse(exchange, 200, response);
            } else {
                sendResponse(exchange, 404, "{\"error\": \"Doctor not found\"}");
            }
        } else {
            sendResponse(exchange, 404, "{\"error\": \"Not found\"}");
        }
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

        // Parse doctor data
        Doctor doctor = gson.fromJson(requestBody.toString(), Doctor.class);

        // Generate ID if not provided
        if (doctor.getId() == null || doctor.getId().isEmpty()) {
            doctor.setId(dataManager.generateId("DOC"));
        }

        // Add doctor
        dataManager.addDoctor(doctor);

        // Send response
        String response = gson.toJson(doctor);
        sendResponse(exchange, 201, response);
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
