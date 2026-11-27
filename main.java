import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

import Helpers.Appointment;
import Roles.*;
import Roles.Person.Role;

public class main {
    static MedicalOffice MO = new MedicalOffice();
    static Scanner sc = new Scanner(System.in);
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        if (MO.people.size() == 0) {
            System.out.println("No staff registered yet.");
            System.out.println("Load demo data? (Y = yes, N = create the first secretary manually):");
            if (sc.nextLine().trim().equalsIgnoreCase("Y")) {
                loadDemoData();
            } else {
                System.out.println("Please enter the secretary name:");
                String name = sc.nextLine().trim();
                System.out.println("Please enter the secretary phone:");
                long phone = readLong();
                System.out.println("Please enter the secretary DOB (MMDDYY):");
                int dob = readInt();
                int id = MO.register(Role.SECRETARY, name, phone, dob);
                System.out.println("Your ID is " + id);
                secretaryMenu((Secretary) MO.findById(id));
            }
        }
        start_screen();
    }

    public static void start_screen() {
        while (true) {
            System.out.println("""
                    Welcome to the medical office system.
                    Please type the role you have:
                    D = Doctor
                    N = Nurse
                    S = Secretary
                    P = Patient
                    Q = Quit
                    Enter here:""");

            String result = sc.nextLine().trim().toUpperCase();
            switch (result) {
                case "Q" -> { return; }
                case "D", "N", "S", "P" -> {
                    Person p = id_menu(result);
                    if (p instanceof Doctor d) doctorMenu(d);
                    else if (p instanceof Nurse n) nurseMenu(n);
                    else if (p instanceof Secretary s) secretaryMenu(s);
                    else if (p instanceof Patient pt) patientMenu(pt);
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Asks for an ID until it belongs to a person with the chosen role
    public static Person id_menu(String role) {
        System.out.println("Welcome, please enter your ID: ");
        while (true) {
            Person p = MO.findById(readInt());
            if (p == null) {
                System.out.println("ID wasn't found, please enter again: ");
            } else if (!matchesRole(role, p)) {
                System.out.println("That ID doesn't belong to that role, please enter again: ");
            } else {
                return p;
            }
        }
    }

    static boolean matchesRole(String role, Person p) {
        return switch (role) {
            case "D" -> p instanceof Doctor;
            case "N" -> p instanceof Nurse;
            case "S" -> p instanceof Secretary;
            case "P" -> p instanceof Patient;
            default -> false;
        };
    }

    public static void secretaryMenu(Secretary s) {
        System.out.println("");
        System.out.println("Welcome Secretary " + s.getName() + " - ID: " + s.getID());

        boolean running = true;
        while (running) {
            System.out.println("""
                    MENU:
                     1 - Register a new person
                     2 - Schedule appointment
                     3 - Cancel appointment
                     4 - Add patient to waiting queue
                     5 - Add emergency patient
                     6 - Show waiting patients
                     7 - Show available doctors
                     8 - Find doctors by specialty
                     9 - Show today's appointments
                     10 - Show patient history
                     11 - Remove an employee
                     12 - Show recent completed visits
                     0 - Log out
                    """);

            try {
                switch (readInt()) {
                    case 1 -> registerPersonFlow();
                    case 2 -> {
                        System.out.print("Doctor ID: ");
                        int doctorId = readInt();
                        System.out.print("Patient ID: ");
                        int patientId = readInt();
                        System.out.print("Start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim(), FMT);
                        System.out.print("Duration in minutes: ");
                        LocalDateTime end = start.plusMinutes(readInt());

                        var r = MO.createAppointment(doctorId, patientId, start, end);
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 3 -> {
                        System.out.print("Doctor ID: ");
                        int doctorId = readInt();
                        System.out.print("Start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim(), FMT);
                        var r = MO.cancelAppointment(doctorId, start);
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 4 -> {
                        System.out.print("Patient ID: ");
                        int patientId = readInt();
                        var r = MO.addToWaiting(patientId, readSpecialty());
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 5 -> {
                        System.out.print("Patient ID: ");
                        int patientId = readInt();
                        System.out.print("Urgency (higher = more urgent): ");
                        int urgency = readInt();
                        var r = MO.addEmergency(patientId, urgency, readSpecialty());
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 6 -> {
                        System.out.println("-- Emergencies --");
                        for (Patient p : MO.getEmergencyPatients())
                            System.out.println(p.getID() + " | " + p.getName());
                        System.out.println("-- Waiting --");
                        for (Patient p : MO.getWaitingPatients())
                            System.out.println(p.getID() + " | " + p.getName() + " | " + p.getSpecialty());
                    }
                    case 7 -> {
                        for (Doctor d : MO.getAvailableDoctors())
                            System.out.println(d.getID() + " | " + d.getName() + " | " + d.getConcentration());
                    }
                    case 8 -> {
                        System.out.print("Specialty (GENERAL:General ophthalmologist, PEDIATRIC:Pediatric ophthalmologist, NEURO: Neuro-ophthalmologist, RETINA: Retinologist): ");
                        Role role = Role.valueOf(sc.nextLine().trim().toUpperCase());
                        for (Doctor d : MO.findDoctorsBySpecialty(role))
                            System.out.println(d.getID() + " | " + d.getName());
                    }
                    case 9 -> {
                        for (Appointment a : MO.getTodayAppointments())
                            System.out.println(a);
                    }
                    case 10 -> {
                        System.out.print("Patient ID: ");
                        var history = MO.getHistory(readInt());
                        if (history == null) System.out.println("patient not found");
                        else for (Appointment a : history) System.out.println(a);
                    }
                    case 11 -> {
                        System.out.print("Employee ID: ");
                        var r = MO.removeEmployee(readInt());
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 12 -> {
                        for (Appointment a : MO.getRecentCompleted(5))
                            System.out.println(a);
                    }
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Wrong date format, use yyyy-MM-dd HH:mm");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    static void doctorMenu(Doctor d){ 
        boolean running = true;
        while (running) {
            System.out.println("");
            System.out.println("Welcome " + d.getName() + " - ID: " + d.getID());
            System.out.println("""
                    MENU:
                     1 - Check patient history
                     2 - Call next patient
                     3 - Show my appointments
                     4 - Start a scheduled appointment
                     5 - Finish the current visit and register it
                     0 - Log out
                    """);
            try {
                switch (readInt()) {
                    case 1 -> {
                        System.out.print("Patient ID: ");
                        int patientId = readInt();
                        if (!(MO.findById(patientId) instanceof Patient patient)) {
                            System.out.println("Patient not found");
                            break;
                        }
                        ArrayList<Appointment> history = patient.getHistory();
                        System.out.println(patient.getName() + ": History | ID: " + patient.getID());
                        if (history.isEmpty()) System.out.println("No history on record");
                        for (Appointment a : history) System.out.println(a);
                    }

                    case 2 -> {
                        var r = MO.assignNext(d.getID());
                        System.out.println(r.key() + ": " + r.value());
                        if (r.key() == MedicalOffice.Status_Function.SUCCESS && d.getCurrentPatient() != null) {
                            String v = d.getCurrentPatient().getVitals();
                            System.out.println("Vitals: " + (v == null ? "not recorded" : v));
                        }
                    }
                    case 3 -> {
                        if (d.getAppointments().isEmpty()) System.out.println("No upcoming appointments");
                        for (Appointment a : d.getAppointments()) System.out.println(a);
                    }
                    case 4 -> {
                        System.out.print("Start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim(), FMT);
                        var r = MO.startVisit(d.getID(), start);
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 5 -> {
                        // if the doctor is with a walk-in, finish it; otherwise ask for the appointment start
                        if (d.getCurrentPatient() != null) {
                            var r = MO.finishCurrentVisit(d.getID());
                            System.out.println(r.key() + ": " + r.value());
                        } else {
                            System.out.print("Start of the appointment (yyyy-MM-dd HH:mm): ");
                            LocalDateTime start = LocalDateTime.parse(sc.nextLine().trim(), FMT);
                            var r = MO.registerVisit(d.getID(), start);
                            System.out.println(r.key() + ": " + r.value());
                        }
                    }
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Wrong date format, use yyyy-MM-dd HH:mm");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    static void nurseMenu(Nurse n) {
        System.out.println("");
        System.out.println("Welcome Nurse " + n.getName() + " - ID: " + n.getID());
        boolean running = true;
        while (running) {
            System.out.println("""
                    MENU:
                     1 - Show emergency and waiting patients
                     2 - Record patient vital signs
                     3 - Show patient vital signs
                     4 - Show available doctors
                     0 - Log out
                    """);
            try {
                switch (readInt()) {
                    case 1 -> {
                        System.out.println("-- Emergencies --");
                        for (Patient p : MO.getEmergencyPatients())
                            System.out.println(p.getID() + " | " + p.getName());
                        System.out.println("-- Waiting --");
                        for (Patient p : MO.getWaitingPatients())
                            System.out.println(p.getID() + " | " + p.getName() + " | " + p.getSpecialty());
                    }
                    case 2 -> {
                        System.out.print("Patient ID: ");
                        int id = readInt();
                        System.out.print("Vitals (e.g. BP 120/80, HR 72, Temp 98.6F): ");
                        var r = MO.recordVitals(id, sc.nextLine().trim());
                        System.out.println(r.key() + ": " + r.value());
                    }
                    case 3 -> {
                        System.out.print("Patient ID: ");
                        String v = MO.getVitals(readInt());
                        System.out.println(v == null ? "No vitals recorded" : v);
                    }
                    case 4 -> {
                        for (Doctor d : MO.getAvailableDoctors())
                            System.out.println(d.getID() + " | " + d.getName() + " | " + d.getConcentration());
                    }
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    static void patientMenu(Patient p) {
        System.out.println("");
        System.out.println("Welcome " + p.getName() + " - ID: " + p.getID());
        boolean running = true;
        while (running) {
            System.out.println("""
                    MENU:
                     1 - My visit history
                     2 - My upcoming appointments
                     3 - I have arrived (join waiting queue)
                     0 - Log out
                    """);
            switch (readInt()) {
                case 1 -> {
                    var history = p.getHistory();
                    if (history.isEmpty()) System.out.println("No history on record");
                    for (Appointment a : history) System.out.println(a);
                }
                case 2 -> {
                    var list = MO.getAppointmentsOf(p.getID());
                    if (list.isEmpty()) System.out.println("No upcoming appointments");
                    for (Appointment a : list) System.out.println(a);
                }
                case 3 -> {
                    var r = MO.addToWaiting(p.getID(), readSpecialty());
                    System.out.println(r.key() + ": " + r.value());
                }
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    static void registerPersonFlow() {
        System.out.print("Role (GENERAL:General ophthalmologist, PEDIATRIC:Pediatric ophthalmologist, NEURO: Neuro-ophthalmologist, RETINA: Retinologist, NURSE, SECRETARY, PATIENT): ");
        Role role;
        try {
            role = Role.valueOf(sc.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown role.");
            return;
        }
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Phone: ");
        long phone = readLong();
        System.out.print("DOB (MMDDYY): ");
        int dob = readInt();

        int id = MO.register(role, name, phone, dob);
        System.out.println("Registered with ID " + id);
    }

    static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Not a number, try again: ");
            }
        }
    }

    static long readLong() {
        while (true) {
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Not a number, try again: ");
            }
        }
    }

    static Role readSpecialty() {
        while (true) {
            System.out.print("Specialty needed (GENERAL, PEDIATRIC, NEURO, RETINA): ");
            try {
                Role r = Role.valueOf(sc.nextLine().trim().toUpperCase());
                if (r == Role.GENERAL || r == Role.PEDIATRIC || r == Role.NEURO || r == Role.RETINA)
                    return r;
            } catch (IllegalArgumentException e) { /* fall through */ }
            System.out.println("Invalid specialty.");
        }
    }

    static void loadDemoData() {
        int gen   = MO.register(Role.GENERAL,   "Dr. Ana Rivera",   7875550101L, 31580);
        int ped   = MO.register(Role.PEDIATRIC, "Dr. Luis Torres",  7875550102L, 52278);
        int neuro = MO.register(Role.NEURO,     "Dr. Carmen Soto",  7875550103L, 81275);
        int ret   = MO.register(Role.RETINA,    "Dr. Pedro Vega",   7875550104L, 11070);
        int nurse = MO.register(Role.NURSE,     "Nurse Maria Lopez", 7875550105L, 62590);
        int sec   = MO.register(Role.SECRETARY, "Sofia Diaz",       7875550106L, 91585);
    
        int p1 = MO.register(Role.PATIENT, "Juan Perez",   7875550201L, 21590);
        int p2 = MO.register(Role.PATIENT, "Laura Gomez",  7875550202L, 71288);
        int p3 = MO.register(Role.PATIENT, "Carlos Ruiz",  7875550203L, 41275);
        int p4 = MO.register(Role.PATIENT, "Elena Matos",  7875550204L, 101099);
        int p5 = MO.register(Role.PATIENT, "Sara Nieves", 7875550205L, 30119);
    
        // Appointments: one in 2 hours, one tomorrow at 09:00
        LocalDateTime soon = LocalDateTime.now().plusHours(2).withSecond(0).withNano(0);
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        MO.createAppointment(gen, p1, soon, soon.plusMinutes(30));
        MO.createAppointment(ped, p2, tomorrow, tomorrow.plusMinutes(45));
    
        // Queues: p3 waiting normally, p4 as an emergency

        MO.addToWaiting(p3, Role.GENERAL);
        MO.addToWaiting(p5, Role.PEDIATRIC);
        MO.addEmergency(p4, 8, Role.GENERAL);
    
        System.out.println("""
                Demo data loaded. IDs to log in with:
                  Doctors:   General %d | Pediatric %d | Neuro %d | Retina %d
                  Nurse:     %d
                  Secretary: %d
                  Patients:  Juan %d | Laura %d | Carlos %d (waiting) | Elena %d (emergency)
                """.formatted(gen, ped, neuro, ret, nurse, sec, p1, p2, p3, p4));
    }
}