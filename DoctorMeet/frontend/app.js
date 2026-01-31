// API Base URL
const API_BASE = 'http://localhost:8000/api';

// Global state
let currentBooking = null;
let timeSlotCounter = 0;

// Initialize the application
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
    setupEventListeners();
    addInitialTimeSlot(); // Add one time slot by default
});

function initializeApp() {
    loadDoctors();
    loadNotifications();
    
    // Refresh notifications every 5 seconds
    setInterval(() => {
        loadNotifications();
        loadDoctors(); // Refresh doctors too to show updated patient counts
    }, 5000);
}

function setupEventListeners() {
    // Add doctor form
    document.getElementById('addDoctorForm').addEventListener('submit', handleAddDoctor);
    
    // Add time slot button
    document.getElementById('addTimeSlotBtn').addEventListener('click', addTimeSlot);
    
    // Booking form
    document.getElementById('bookingForm').addEventListener('submit', handleBookAppointment);
    
    // Modal close button
    document.querySelector('.close-btn').addEventListener('click', closeModal);
    
    // Close modal when clicking outside
    document.getElementById('bookingModal').addEventListener('click', (e) => {
        if (e.target.id === 'bookingModal') {
            closeModal();
        }
    });
}

// ============ DOCTOR MANAGEMENT ============

async function handleAddDoctor(e) {
    e.preventDefault();
    
    const name = document.getElementById('doctorName').value;
    const specialization = document.getElementById('specialization').value;
    
    // Collect time slots
    const timeSlots = [];
    const slotInputs = document.querySelectorAll('.time-slot-input');
    
    slotInputs.forEach(slotInput => {
        const startTime = slotInput.querySelector('.start-time').value;
        const endTime = slotInput.querySelector('.end-time').value;
        const maxPatients = parseInt(slotInput.querySelector('.max-patients').value);
        
        if (startTime && endTime && maxPatients) {
            timeSlots.push({
                startTime,
                endTime,
                maxPatients,
                currentPatients: 0,
                appointmentIds: []
            });
        }
    });
    
    if (timeSlots.length === 0) {
        alert('Please add at least one time slot!');
        return;
    }
    
    const doctor = {
        name,
        specialization,
        timeSlots
    };
    
    try {
        const response = await fetch(`${API_BASE}/doctors`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(doctor)
        });
        
        if (response.ok) {
            alert('Doctor added successfully!');
            document.getElementById('addDoctorForm').reset();
            document.getElementById('timeSlotsContainer').innerHTML = '';
            addInitialTimeSlot();
            loadDoctors();
        } else {
            alert('Failed to add doctor. Please try again.');
        }
    } catch (error) {
        console.error('Error adding doctor:', error);
        alert('Error adding doctor. Check console for details.');
    }
}

function addInitialTimeSlot() {
    timeSlotCounter = 0;
    addTimeSlot();
}

function addTimeSlot() {
    const container = document.getElementById('timeSlotsContainer');
    const slotId = timeSlotCounter++;
    
    const slotDiv = document.createElement('div');
    slotDiv.className = 'time-slot-input';
    slotDiv.innerHTML = `
        <div class="form-group">
            <label>Start Time</label>
            <input type="time" class="start-time" required>
        </div>
        <div class="form-group">
            <label>End Time</label>
            <input type="time" class="end-time" required>
        </div>
        <div class="form-group">
            <label>Max Patients</label>
            <input type="number" class="max-patients" min="1" value="3" required>
        </div>
        <div class="form-group">
            <label>&nbsp;</label>
            <button type="button" class="btn btn-danger btn-small" onclick="removeTimeSlot(this)">Remove</button>
        </div>
    `;
    
    container.appendChild(slotDiv);
}

function removeTimeSlot(button) {
    const slotInput = button.closest('.time-slot-input');
    slotInput.remove();
}

async function loadDoctors() {
    try {
        const response = await fetch(`${API_BASE}/doctors`);
        const doctors = await response.json();
        
        const container = document.getElementById('doctorsContainer');
        
        if (doctors.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <p>No doctors available yet.</p>
                    <p>Use the Admin Panel above to add doctors.</p>
                </div>
            `;
            return;
        }
        
        container.innerHTML = doctors.map(doctor => createDoctorCard(doctor)).join('');
    } catch (error) {
        console.error('Error loading doctors:', error);
        document.getElementById('doctorsContainer').innerHTML = 
            '<div class="loading">Error loading doctors. Please refresh.</div>';
    }
}

function createDoctorCard(doctor) {
    const timeSlotsHTML = doctor.timeSlots.map(slot => {
        const isFull = slot.currentPatients >= slot.maxPatients;
        const capacityClass = isFull ? 'full' : 'available';
        
        return `
            <div class="time-slot-card">
                <div class="time-slot-info">
                    <div class="time-slot-time">${formatTime(slot.startTime)} - ${formatTime(slot.endTime)}</div>
                    <div class="time-slot-capacity ${capacityClass}">
                        ${slot.currentPatients}/${slot.maxPatients} patients
                    </div>
                </div>
                ${!isFull ? `
                    <button class="btn btn-success btn-small" 
                            onclick='openBookingModal(${JSON.stringify(doctor)}, ${JSON.stringify(slot)})'>
                        Book
                    </button>
                ` : `
                    <span class="notification-badge busy">Full</span>
                `}
            </div>
        `;
    }).join('');
    
    return `
        <div class="doctor-card">
            <div class="doctor-header">
                <h3>${doctor.name}</h3>
                <p class="doctor-specialization">${doctor.specialization}</p>
            </div>
            <div class="time-slots-list">
                ${timeSlotsHTML}
            </div>
        </div>
    `;
}

// ============ APPOINTMENT BOOKING ============

function openBookingModal(doctor, timeSlot) {
    currentBooking = { doctor, timeSlot };
    
    document.getElementById('modalDoctorName').textContent = 
        `${doctor.name} - ${doctor.specialization}`;
    document.getElementById('modalTimeSlot').textContent = 
        `${formatTime(timeSlot.startTime)} - ${formatTime(timeSlot.endTime)}`;
    
    document.getElementById('bookingModal').classList.add('show');
}

function closeModal() {
    document.getElementById('bookingModal').classList.remove('show');
    document.getElementById('bookingForm').reset();
    currentBooking = null;
}

async function handleBookAppointment(e) {
    e.preventDefault();
    
    if (!currentBooking) return;
    
    const patientName = document.getElementById('patientName').value;
    const patientContact = document.getElementById('patientContact').value;
    
    const appointment = {
        doctorId: currentBooking.doctor.id,
        patientName,
        patientContact,
        startTime: currentBooking.timeSlot.startTime,
        endTime: currentBooking.timeSlot.endTime
    };
    
    try {
        const response = await fetch(`${API_BASE}/appointments`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(appointment)
        });
        
        if (response.ok) {
            alert('Appointment booked successfully!');
            closeModal();
            loadDoctors();
            loadNotifications();
        } else {
            const error = await response.json();
            alert('Failed to book appointment: ' + (error.error || 'Unknown error'));
        }
    } catch (error) {
        console.error('Error booking appointment:', error);
        alert('Error booking appointment. Check console for details.');
    }
}

// ============ NOTIFICATIONS ============

async function loadNotifications() {
    try {
        const response = await fetch(`${API_BASE}/notifications/available`);
        const notifications = await response.json();
        
        const container = document.getElementById('notificationContainer');
        
        if (notifications.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <p>No doctors available yet.</p>
                </div>
            `;
            return;
        }
        
        container.innerHTML = notifications.map(notification => 
            createNotificationCard(notification)
        ).join('');
    } catch (error) {
        console.error('Error loading notifications:', error);
    }
}

function createNotificationCard(notification) {
    const isFree = notification.isFree;
    const statusClass = isFree ? 'available' : 'busy';
    const badgeText = isFree ? 'Available' : 'Busy';
    
    let statusMessage = '';
    if (isFree && notification.availableSlots.length > 0) {
        const slots = notification.availableSlots
            .map(s => `${formatTime(s.startTime)}-${formatTime(s.endTime)}`)
            .join(', ');
        statusMessage = `Available slots: ${slots}`;
    } else if (notification.busySlots.length > 0) {
        const nextSlot = notification.busySlots[0];
        statusMessage = `Busy until ${formatTime(nextSlot.endTime)}`;
    } else {
        statusMessage = 'No slots available';
    }
    
    return `
        <div class="notification-card ${statusClass}">
            <div class="notification-info">
                <h3>${notification.doctorName}</h3>
                <p>${notification.specialization} • ${statusMessage}</p>
            </div>
            <span class="notification-badge ${statusClass}">${badgeText}</span>
        </div>
    `;
}

// ============ UTILITY FUNCTIONS ============

function formatTime(time) {
    if (!time) return '';
    
    // If time is already in "HH:MM AM/PM" format, return as is
    if (time.includes('AM') || time.includes('PM')) {
        return time;
    }
    
    // Otherwise, convert from "HH:MM" to "HH:MM AM/PM"
    const [hours, minutes] = time.split(':');
    const hour = parseInt(hours);
    const ampm = hour >= 12 ? 'PM' : 'AM';
    const displayHour = hour === 0 ? 12 : (hour > 12 ? hour - 12 : hour);
    
    return `${displayHour}:${minutes} ${ampm}`;
}
