# 🏥 DoctorMeet - Online Appointment System

A comprehensive Java-based mini-project for managing doctor appointments with real-time patient tracking and availability notifications.

## 📋 Features

- **Admin Panel**: Add doctors with name, specialization, and multiple time slots
- **Patient Booking**: View available doctors and book appointments
- **Real-time Tracking**: Monitor patient count per time slot
- **Smart Notifications**: Auto-updates showing when doctors are available/busy
- **Data Persistence**: All data stored in JSON files
- **Modern UI**: Beautiful, responsive interface with dark mode and glassmorphism effects

## 🛠️ Technology Stack

- **Backend**: Pure Java with `com.sun.net.httpserver.HttpServer`
- **Frontend**: HTML5, CSS3, JavaScript (ES6+)
- **Data Storage**: JSON files (Gson library)
- **Port**: Server runs on `localhost:8000`

## 📁 Project Structure

```
DoctorMeet/
├── src/
│   ├── models/
│   │   ├── Doctor.java          # Doctor model
│   │   ├── TimeSlot.java        # Time slot model
│   │   └── Appointment.java     # Appointment model
│   ├── handlers/
│   │   ├── DoctorHandler.java   # Doctor API endpoints
│   │   ├── AppointmentHandler.java  # Appointment API
│   │   ├── NotificationHandler.java # Notification API
│   │   └── StaticFileHandler.java   # Serve frontend files
│   ├── utils/
│   │   └── DataManager.java     # JSON data management
│   └── DoctorMeetServer.java    # Main server class
├── frontend/
│   ├── index.html               # Main HTML page
│   ├── styles.css               # Styling
│   └── app.js                   # Frontend logic
├── data/
│   ├── doctors.json             # Doctor data storage
│   └── appointments.json        # Appointment data storage
├── lib/                         # External libraries (auto-downloaded)
├── bin/                         # Compiled classes (auto-generated)
├── compile_and_run.bat          # Windows run script
├── compile_and_run.sh           # Linux/Mac run script
└── README.md                    # This file
```

## 🚀 How to Run

### Windows

1. **Ensure Java is installed**:
   ```cmd
   java -version
   ```
   If not installed, download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)

2. **Run the application**:
   ```cmd
   cd DoctorMeet
   compile_and_run.bat
   ```

### Linux/Mac

1. **Ensure Java is installed**:
   ```bash
   java -version
   ```

2. **Make the script executable**:
   ```bash
   cd DoctorMeet
   chmod +x compile_and_run.sh
   ```

3. **Run the application**:
   ```bash
   ./compile_and_run.sh
   ```

### What the Scripts Do

The scripts automatically:
1. Download the Gson library (if not present)
2. Compile all Java files
3. Start the server on `http://localhost:8000`

## 📱 How to Use

### 1. Access the Application
Open your web browser and navigate to: `http://localhost:8000`

### 2. Add a Doctor (Admin Panel)
- Enter doctor's **Name** (e.g., "Dr. Sarah Smith")
- Enter **Specialization** (e.g., "Cardiologist")
- Click **"+ Add Time Slot"** to add available times
- For each slot, specify:
  - **Start Time** (e.g., 09:00)
  - **End Time** (e.g., 10:00)
  - **Max Patients** (default: 3)
- Click **"Add Doctor"**

### 3. Book an Appointment (Patient View)
- Scroll to **"Available Doctors"** section
- Find your doctor and preferred time slot
- Click **"Book"** button (if slot is not full)
- Enter your **Name** and **Contact Number**
- Click **"Confirm Booking"**

### 4. Monitor Availability
- The **"Live Availability Status"** section updates every 5 seconds
- Shows which doctors are **Available** (green) or **Busy** (orange)
- Displays available time slots for each doctor

## 🔌 API Endpoints

### Doctors
- `GET /api/doctors` - Get all doctors
- `GET /api/doctors/{id}` - Get specific doctor
- `POST /api/doctors` - Add new doctor

### Appointments
- `GET /api/appointments` - Get all appointments
- `POST /api/appointments` - Book appointment
- `DELETE /api/appointments/{id}` - Cancel appointment

### Notifications
- `GET /api/notifications/available` - Get doctor availability status
- `GET /api/doctors/{id}/status` - Check specific doctor status

## 💾 Data Persistence

All data is automatically saved to JSON files in the `data/` directory:
- `doctors.json` - Stores doctor information and time slots
- `appointments.json` - Stores all appointment records

Data persists across server restarts.

## 🎨 UI Features

- **Dark Mode Theme**: Professional medical color scheme
- **Glassmorphism Effects**: Modern translucent card designs
- **Smooth Animations**: Micro-interactions for better UX
- **Real-time Updates**: Auto-refresh every 5 seconds
- **Responsive Design**: Works on desktop, tablet, and mobile
- **Accessibility**: Semantic HTML and proper color contrast

## 🔧 Manual Compilation (Advanced)

If you prefer manual compilation:

### Windows
```cmd
mkdir bin lib
REM Download Gson manually to lib folder
javac -d bin -cp "lib\gson-2.10.1.jar" src\models\*.java src\utils\*.java src\handlers\*.java src\DoctorMeetServer.java
java -cp "bin;lib\gson-2.10.1.jar" DoctorMeetServer
```

### Linux/Mac
```bash
mkdir -p bin lib
# Download Gson manually to lib folder
javac -d bin -cp "lib/gson-2.10.1.jar" src/models/*.java src/utils/*.java src/handlers/*.java src/DoctorMeetServer.java
java -cp "bin:lib/gson-2.10.1.jar" DoctorMeetServer
```

## 🐛 Troubleshooting

### Port Already in Use
If you see "Address already in use" error:
```cmd
# Windows - Find and kill process on port 8000
netstat -ano | findstr :8000
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8000
kill -9 <PID>
```

### Gson Library Missing
The scripts should auto-download Gson. If it fails, manually download:
- URL: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
- Place in: `DoctorMeet/lib/gson-2.10.1.jar`

### Compilation Errors
Ensure you're using Java 8 or higher:
```cmd
java -version
javac -version
```

## 📸 Screenshots

The application features:
- **Admin Panel**: Intuitive form to add doctors and time slots
- **Doctor Cards**: Display doctors with their specializations and available slots
- **Booking Modal**: Clean popup for appointment confirmation
- **Live Notifications**: Real-time status updates with color-coded badges

## 👨‍💻 Developer

This project was created as a Java mini-project demonstrating:
- RESTful API design
- JSON data persistence
- Modern web UI/UX
- Real-time updates
- MVC architecture

## 📝 License

This is a mini-project for educational purposes.

## 🎯 Future Enhancements

Possible improvements:
- Email notifications to patients
- Doctor login system
- Appointment history and reports
- Calendar view for appointments
- Search and filter functionality
- SMS integration
- Payment gateway

---

**Enjoy using DoctorMeet! 🏥**
