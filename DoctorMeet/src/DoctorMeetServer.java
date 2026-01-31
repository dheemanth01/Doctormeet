import com.sun.net.httpserver.*;
import handlers.*;
import utils.DataManager;
import java.io.IOException;
import java.net.InetSocketAddress;

public class DoctorMeetServer {
    private static final int PORT = 8000;
    private static HttpServer server;

    public static void main(String[] args) {
        try {
            // Initialize data manager
            DataManager dataManager = DataManager.getInstance();
            System.out.println("Data Manager initialized");

            // Create HTTP server
            server = HttpServer.create(new InetSocketAddress(PORT), 0);

            // Register API handlers
            server.createContext("/api/doctors", new DoctorHandler());
            server.createContext("/api/appointments", new AppointmentHandler());
            server.createContext("/api/notifications", new NotificationHandler());

            // Register static file handler for frontend
            server.createContext("/", new StaticFileHandler("frontend"));

            // Set executor and start server
            server.setExecutor(null); // creates a default executor
            server.start();

            System.out.println("===========================================");
            System.out.println("  DoctorMeet Server Started Successfully!");
            System.out.println("===========================================");
            System.out.println("  Server URL: http://localhost:" + PORT);
            System.out.println("  Open this URL in your web browser");
            System.out.println("===========================================");
            System.out.println("\nPress Ctrl+C to stop the server\n");

            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n\nShutting down server...");
                server.stop(0);
                System.out.println("Server stopped successfully!");
            }));

        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
