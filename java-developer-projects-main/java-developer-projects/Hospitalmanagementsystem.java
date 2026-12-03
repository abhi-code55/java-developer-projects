import java.time.LocalDate;
import java.util.*;

enum AppointmentStatus {
    SCHEDULED,
    COMPLETED,
    CANCELLED
}
                                                
class Doctor {

    private final int id;
    private final String name;
    private final String specialization;
    private final double fee;

    private final Set<String> slots = new LinkedHashSet<>();

    public Doctor(int id, String name, String specialization, double fee) {

        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.fee = fee;

        slots.addAll(Arrays.asList(
                "09:00",
                "10:00",
                "11:00",
                "12:00",
                "14:00",
                "15:00",
                "16:00",
                "17:00"
        ));
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getFee() {
        return fee;
    }

    public Set<String> getSlots() {
        return slots;
    }

    public boolean bookSlot(String slot) {
        return slots.remove(slot);
    }

    public void releaseSlot(String slot) {
        slots.add(slot);
    }

    public void display() {

        System.out.println(
                "ID: " + id +
                " | Dr. " + name +
                " | " + specialization +
                " | Fee: Rs." + String.format("%.2f", fee)
        );

        System.out.println(
                "Available Slots: " + slots
        );
    }
}

class Patient {

    private final int id;
    private final String name;
    private final int age;
    private final String gender;
    private final String phone;

    private boolean admitted;
    private String room;

    private final List<String> history = new ArrayList<>();

    public Patient(
            int id,
            String name,
            int age,
            String gender,
            String phone
    ) {

        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAdmitted() {
        return admitted;
    }

    public List<String> getHistory() {
        return history;
    }

    public void admit(String room) {
        admitted = true;
        this.room = room;
    }

    public void discharge() {
        admitted = false;
        room = null;
    }

    public void addHistory(String entry) {
        history.add(entry);
    }

    public void display() {

        System.out.println(
                "ID: " + id +
                " | Name: " + name +
                " | Age: " + age +
                " | Gender: " + gender +
                " | Phone: " + phone +
                " | Status: " +
                (admitted
                        ? "Admitted (" + room + ")"
                        : "Not Admitted")
        );
    }
}

class Appointment {

    private final int id;
    private final Patient patient;
    private final Doctor doctor;
    private final String slot;
    private final LocalDate date;

    private AppointmentStatus status;
    private String prescription;

    public Appointment(
            int id,
            Patient patient,
            Doctor doctor,
            String slot,
            LocalDate date
    ) {

        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
        this.date = date;
        this.status = AppointmentStatus.SCHEDULED;
    }

    public int getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getSlot() {
        return slot;
    }

    public LocalDate getDate() {
        return date;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void complete(String prescription) {

        this.status = AppointmentStatus.COMPLETED;
        this.prescription = prescription;

        patient.addHistory(
                date +
                " - Dr. " +
                doctor.getName() +
                " (" +
                doctor.getSpecialization() +
                ") - " +
                prescription
        );
    }

    public void cancel() {
        status = AppointmentStatus.CANCELLED;
    }

    public void display() {

        System.out.println(
                "ID: " + id +
                " | Patient: " + patient.getName() +
                " | Doctor: Dr. " + doctor.getName() +
                " | Date: " + date +
                " | Time: " + slot +
                " | Status: " + status
        );

        if (prescription != null) {
            System.out.println(
                    "Prescription: " + prescription
            );
        }
    }
}

class Bill {

    private final int id;
    private final Patient patient;

    private double consultation;
    private double room;
    private double medicine;
    private double tests;
    private double emergency;

    public Bill(int id, Patient patient) {
        this.id = id;
        this.patient = patient;
    }

    public void addConsultation(double amount) {
        consultation += amount;
    }

    public void addRoom(double amount) {
        room += amount;
    }

    public void addMedicine(double amount) {
        medicine += amount;
    }

    public void addTests(double amount) {
        tests += amount;
    }

    public void addEmergency(double amount) {
        emergency += amount;
    }

    public double total() {

        return consultation +
                room +
                medicine +
                tests +
                emergency;
    }

    public void print() {

        System.out.println();
        System.out.println("=================================");
        System.out.println("          HOSPITAL BILL");
        System.out.println("=================================");

        System.out.println("Bill ID     : " + id);
        System.out.println("Patient     : " + patient.getName());

        System.out.printf(
                "Consultation: Rs.%.2f%n",
                consultation
        );

        System.out.printf(
                "Room        : Rs.%.2f%n",
                room
        );

        System.out.printf(
                "Medicine    : Rs.%.2f%n",
                medicine
        );

        System.out.printf(
                "Tests       : Rs.%.2f%n",
                tests
        );

        System.out.printf(
                "Emergency   : Rs.%.2f%n",
                emergency
        );

        System.out.println("---------------------------------");

        System.out.printf(
                "TOTAL       : Rs.%.2f%n",
                total()
        );

        System.out.println("=================================");
    }
}

public class Hospitalmanagementsystem {

    private final Map<Integer, Doctor> doctors =
            new LinkedHashMap<>();

    private final Map<Integer, Patient> patients =
            new LinkedHashMap<>();

    private final List<Appointment> appointments =
            new ArrayList<>();

    private final Scanner scanner =
            new Scanner(System.in);

    private int appointmentId = 1001;
    private int billId = 5001;

    public void addDoctor(
            int id,
            String name,
            String specialization,
            double fee
    ) {

        if (doctors.containsKey(id)) {
            System.out.println(
                    "Doctor ID already exists."
            );
            return;
        }

        if (fee < 0) {
            System.out.println(
                    "Fee cannot be negative."
            );
            return;
        }

        doctors.put(
                id,
                new Doctor(
                        id,
                        name,
                        specialization,
                        fee
                )
        );

        System.out.println(
                "Doctor added successfully."
        );
    }

    public void registerPatient(
            int id,
            String name,
            int age,
            String gender,
            String phone
    ) {

        if (patients.containsKey(id)) {
            System.out.println(
                    "Patient ID already exists."
            );
            return;
        }

        if (age <= 0 || age > 120) {
            System.out.println(
                    "Invalid age."
            );
            return;
        }

        patients.put(
                id,
                new Patient(
                        id,
                        name,
                        age,
                        gender,
                        phone
                )
        );

        System.out.println(
                "Patient registered successfully."
        );
    }

    public void showDoctors() {

        if (doctors.isEmpty()) {
            System.out.println(
                    "No doctors found."
            );
            return;
        }

        System.out.println();
        System.out.println("========== DOCTORS ==========");

        for (Doctor doctor : doctors.values()) {
            doctor.display();
            System.out.println("-----------------------------");
        }
    }

    public void showPatients() {

        if (patients.isEmpty()) {
            System.out.println(
                    "No patients found."
            );
            return;
        }

        System.out.println();
        System.out.println("========== PATIENTS ==========");

        for (Patient patient : patients.values()) {
            patient.display();
            System.out.println("------------------------------");
        }
    }

    public void bookAppointment(
            int patientId,
            int doctorId,
            String slot,
            LocalDate date
    ) {

        Patient patient = patients.get(patientId);
        Doctor doctor = doctors.get(doctorId);

        if (patient == null) {
            System.out.println(
                    "Patient not found."
            );
            return;
        }

        if (doctor == null) {
            System.out.println(
                    "Doctor not found."
            );
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            System.out.println(
                    "Past dates are not allowed."
            );
            return;
        }

        if (!doctor.getSlots().contains(slot)) {
            System.out.println(
                    "Invalid or unavailable slot."
            );

            System.out.println(
                    "Available Slots: " +
                    doctor.getSlots()
            );

            return;
        }

        for (Appointment appointment : appointments) {

            if (
                    appointment.getDoctor().getId() == doctorId
                    &&
                    appointment.getDate().equals(date)
                    &&
                    appointment.getSlot().equals(slot)
                    &&
                    appointment.getStatus()
                            == AppointmentStatus.SCHEDULED
            ) {

                System.out.println(
                        "This slot is already booked."
                );

                return;
            }
        }

        doctor.bookSlot(slot);

        Appointment appointment =
                new Appointment(
                        appointmentId++,
                        patient,
                        doctor,
                        slot,
                        date
                );

        appointments.add(appointment);

        System.out.println(
                "Appointment booked successfully."
        );

        appointment.display();
    }

    public void completeAppointment(
            int id,
            String prescription
    ) {

        Appointment appointment =
                findAppointment(id);

        if (appointment == null) {
            System.out.println(
                    "Appointment not found."
            );
            return;
        }

        if (
                appointment.getStatus()
                        != AppointmentStatus.SCHEDULED
        ) {

            System.out.println(
                    "Appointment cannot be completed."
            );

            return;
        }

        appointment.complete(prescription);

        appointment.getDoctor()
                .releaseSlot(
                        appointment.getSlot()
                );

        System.out.println(
                "Appointment completed successfully."
        );
    }

    public void cancelAppointment(int id) {

        Appointment appointment =
                findAppointment(id);

        if (appointment == null) {
            System.out.println(
                    "Appointment not found."
            );
            return;
        }

        if (
                appointment.getStatus()
                        != AppointmentStatus.SCHEDULED
        ) {

            System.out.println(
                    "Only scheduled appointments can be cancelled."
            );

            return;
        }

        appointment.cancel();

        appointment.getDoctor()
                .releaseSlot(
                        appointment.getSlot()
                );

        System.out.println(
                "Appointment cancelled successfully."
        );
    }

    private Appointment findAppointment(int id) {

        for (Appointment appointment : appointments) {

            if (appointment.getId() == id) {
                return appointment;
            }
        }

        return null;
    }

    public void admitPatient(
            int patientId,
            String room
    ) {

        Patient patient =
                patients.get(patientId);

        if (patient == null) {
            System.out.println(
                    "Patient not found."
            );
            return;
        }

        if (patient.isAdmitted()) {
            System.out.println(
                    "Patient is already admitted."
            );
            return;
        }

        if (room.isEmpty()) {
            System.out.println(
                    "Room number cannot be empty."
            );
            return;
        }

        patient.admit(room);

        System.out.println(
                patient.getName() +
                " admitted to room " +
                room
        );
    }

    public void dischargePatient(
            int patientId,
            int days,
            double roomRate,
            double medicine,
            double tests,
            double emergency
    ) {

        Patient patient =
                patients.get(patientId);

        if (patient == null) {
            System.out.println(
                    "Patient not found."
            );
            return;
        }

        if (!patient.isAdmitted()) {
            System.out.println(
                    "Patient is not currently admitted."
            );
            return;
        }

        if (days <= 0) {
            System.out.println(
                    "Days must be greater than zero."
            );
            return;
        }

        if (
                roomRate < 0 ||
                medicine < 0 ||
                tests < 0 ||
                emergency < 0
        ) {

            System.out.println(
                    "Charges cannot be negative."
            );

            return;
        }

        Bill bill =
                new Bill(
                        billId++,
                        patient
                );

        bill.addRoom(
                days * roomRate
        );

        bill.addMedicine(medicine);
        bill.addTests(tests);
        bill.addEmergency(emergency);

        for (Appointment appointment :
                appointments) {

            if (
                    appointment.getPatient()
                            .getId() == patientId
                    &&
                    appointment.getStatus()
                            == AppointmentStatus.COMPLETED
            ) {

                bill.addConsultation(
                        appointment.getDoctor()
                                .getFee()
                );
            }
        }

        bill.print();

        patient.discharge();

        System.out.println(
                "Patient discharged successfully."
        );
    }

    public void showHistory(int patientId) {

        Patient patient =
                patients.get(patientId);

        if (patient == null) {
            System.out.println(
                    "Patient not found."
            );
            return;
        }

        System.out.println();
        System.out.println(
                "========== MEDICAL HISTORY =========="
        );

        if (patient.getHistory().isEmpty()) {

            System.out.println(
                    "No medical history."
            );

            return;
        }

        int count = 1;

        for (String record :
                patient.getHistory()) {

            System.out.println(
                    count++ + ". " + record
            );
        }
    }

    public void showAppointments() {

        if (appointments.isEmpty()) {
            System.out.println(
                    "No appointments found."
            );
            return;
        }

        System.out.println();
        System.out.println(
                "========== APPOINTMENTS =========="
        );

        for (Appointment appointment :
                appointments) {

            appointment.display();

            System.out.println(
                    "-----------------------------------"
            );
        }
    }

    public void searchDoctor(
            String specialization
    ) {

        boolean found = false;

        for (Doctor doctor :
                doctors.values()) {

            if (
                    doctor.getSpecialization()
                            .equalsIgnoreCase(
                                    specialization
                            )
            ) {

                doctor.display();

                System.out.println(
                        "-----------------------------"
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println(
                    "No doctor found."
            );
        }
    }

    public void searchPatient(
            String keyword
    ) {

        boolean found = false;

        for (Patient patient :
                patients.values()) {

            if (
                    patient.getName()
                            .toLowerCase()
                            .contains(
                                    keyword.toLowerCase()
                            )
                    ||
                    String.valueOf(
                            patient.getId()
                    ).equals(keyword)
            ) {

                patient.display();

                found = true;
            }
        }

        if (!found) {
            System.out.println(
                    "No patient found."
            );
        }
    }

    public void dashboard() {

        int scheduled = 0;
        int completed = 0;
        int cancelled = 0;
        int admitted = 0;

        for (Appointment appointment :
                appointments) {

            if (
                    appointment.getStatus()
                            == AppointmentStatus.SCHEDULED
            ) {

                scheduled++;

            } else if (
                    appointment.getStatus()
                            == AppointmentStatus.COMPLETED
            ) {

                completed++;

            } else {

                cancelled++;
            }
        }

        for (Patient patient :
                patients.values()) {

            if (patient.isAdmitted()) {
                admitted++;
            }
        }

        System.out.println();
        System.out.println(
                "========== HOSPITAL DASHBOARD =========="
        );

        System.out.println(
                "Total Doctors           : " +
                doctors.size()
        );

        System.out.println(
                "Total Patients          : " +
                patients.size()
        );

        System.out.println(
                "Admitted Patients       : " +
                admitted
        );

        System.out.println(
                "Scheduled Appointments  : " +
                scheduled
        );

        System.out.println(
                "Completed Appointments  : " +
                completed
        );

        System.out.println(
                "Cancelled Appointments  : " +
                cancelled
        );

        System.out.println(
                "========================================"
        );
    }

    private int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);

                return Integer.parseInt(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Enter a valid number."
                );
            }
        }
    }

    private double readDouble(String message) {

        while (true) {

            try {

                System.out.print(message);

                return Double.parseDouble(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Enter a valid amount."
                );
            }
        }
    }

    private String readString(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    private void addDoctorInput() {

        int id =
                readInt("Doctor ID: ");

        String name =
                readString("Doctor Name: ");

        String specialization =
                readString("Specialization: ");

        double fee =
                readDouble("Consultation Fee: ");

        addDoctor(
                id,
                name,
                specialization,
                fee
        );
    }

    private void addPatientInput() {

        int id =
                readInt("Patient ID: ");

        String name =
                readString("Patient Name: ");

        int age =
                readInt("Age: ");

        String gender =
                readString("Gender: ");

        String phone =
                readString("Phone: ");

        registerPatient(
                id,
                name,
                age,
                gender,
                phone
        );
    }

    private void bookAppointmentInput() {

        int patientId =
                readInt("Patient ID: ");

        int doctorId =
                readInt("Doctor ID: ");

        String slot =
                readString("Time Slot: ");

        String dateInput =
                readString(
                        "Date (YYYY-MM-DD): "
                );

        try {

            LocalDate date =
                    LocalDate.parse(dateInput);

            bookAppointment(
                    patientId,
                    doctorId,
                    slot,
                    date
            );

        } catch (Exception e) {

            System.out.println(
                    "Invalid date. Use YYYY-MM-DD."
            );
        }
    }

    private void completeAppointmentInput() {

        int id =
                readInt("Appointment ID: ");

        String prescription =
                readString("Prescription: ");

        completeAppointment(
                id,
                prescription
        );
    }

    private void cancelAppointmentInput() {

        int id =
                readInt("Appointment ID: ");

        cancelAppointment(id);
    }

    private void admitPatientInput() {

        int id =
                readInt("Patient ID: ");

        String room =
                readString("Room Number: ");

        admitPatient(
                id,
                room
        );
    }

    private void dischargePatientInput() {

        int id =
                readInt("Patient ID: ");

        int days =
                readInt("Number of Days: ");

        double roomRate =
                readDouble(
                        "Room Rate Per Day: "
                );

        double medicine =
                readDouble(
                        "Medicine Charges: "
                );

        double tests =
                readDouble(
                        "Test Charges: "
                );

        double emergency =
                readDouble(
                        "Emergency Charges: "
                );

        dischargePatient(
                id,
                days,
                roomRate,
                medicine,
                tests,
                emergency
        );
    }

    public void run() {

        while (true) {

            System.out.println();
            System.out.println(
                    "========================================"
            );
            System.out.println(
                    "      HOSPITAL MANAGEMENT SYSTEM"
            );
            System.out.println(
                    "========================================"
            );

            System.out.println("1.  Add Doctor");
            System.out.println("2.  Register Patient");
            System.out.println("3.  Show Doctors");
            System.out.println("4.  Show Patients");
            System.out.println("5.  Book Appointment");
            System.out.println("6.  Complete Appointment");
            System.out.println("7.  Cancel Appointment");
            System.out.println("8.  Admit Patient");
            System.out.println("9.  Discharge Patient");
            System.out.println("10. Medical History");
            System.out.println("11. Show Appointments");
            System.out.println("12. Search Doctor");
            System.out.println("13. Search Patient");
            System.out.println("14. Dashboard");
            System.out.println("0.  Exit");

            System.out.println(
                    "========================================"
            );

            int choice =
                    readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addDoctorInput();
                    break;

                case 2:
                    addPatientInput();
                    break;

                case 3:
                    showDoctors();
                    break;

                case 4:
                    showPatients();
                    break;

                case 5:
                    bookAppointmentInput();
                    break;

                case 6:
                    completeAppointmentInput();
                    break;

                case 7:
                    cancelAppointmentInput();
                    break;

                case 8:
                    admitPatientInput();
                    break;

                case 9:
                    dischargePatientInput();
                    break;

                case 10:

                    showHistory(
                            readInt(
                                    "Patient ID: "
                            )
                    );

                    break;

                case 11:
                    showAppointments();
                    break;

                case 12:

                    searchDoctor(
                            readString(
                                    "Specialization: "
                            )
                    );

                    break;

                case 13:

                    searchPatient(
                            readString(
                                    "Patient ID or Name: "
                            )
                    );

                    break;

                case 14:
                    dashboard();
                    break;

                case 0:

                    System.out.println(
                            "Hospital management system closed."
                    );

                    scanner.close();

                    return;

                default:

                    System.out.println(
                            "Invalid choice."
                    );
            }
        }
    }

    public static void main(String[] args) {

        Hospitalmanagementsystem system =
                new Hospitalmanagementsystem();

        system.run();
    }
}

