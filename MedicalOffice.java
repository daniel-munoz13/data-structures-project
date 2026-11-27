import Roles.*;
import Helpers.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

public class MedicalOffice {
    private final IdGenerator gen = new IdGenerator();
    final HashMap<Integer,Person> people = new HashMap<>();
    private final ArrayList<Doctor> doctors = new ArrayList<>();
    private final Queue<Patient> waiting = new LinkedList<>();
    private final Deque<Appointment> completed = new ArrayDeque<>();
    private record Emergency(Patient patient, int urgency, long order) {}
    private long emergencyCounter = 0;
    private final PriorityQueue<Emergency> emergencies = new PriorityQueue<>(
            Comparator.comparingInt(Emergency::urgency).reversed()   // highest urgency first
                    .thenComparingLong(Emergency::order));    

    public enum Status_Function { SUCCESS, ERROR }

    public record Pair<K, V>(K key, V value) {}

    public int register(Person.Role role, String name, long phone, int dob){
        Person p = switch (role) {
            case GENERAL, PEDIATRIC, NEURO, RETINA -> new Doctor(gen, name, phone, dob, role);
            case NURSE     -> new Nurse(gen, name, phone, dob);
            case SECRETARY -> new Secretary(gen, name, phone, dob);
            case PATIENT   -> new Patient(gen, name, phone, dob);
        };

        people.put(p.getID(), p);
        if (p instanceof Doctor d) {
            doctors.add(d);
        }

        return p.getID();
    }

    public Pair<Status_Function, String> removeEmployee(int id) {
        Person p = people.get(id);
        if (p == null || p instanceof Patient)
            return new Pair<>(Status_Function.ERROR, "employee not found");
        if (p instanceof Doctor d) {
            if (!d.getAppointments().isEmpty() || d.getCurrentPatient() != null)
                return new Pair<>(Status_Function.ERROR, "doctor has pending appointments or a patient");
            doctors.remove(d);
        }
        people.remove(id);
        return new Pair<>(Status_Function.SUCCESS, p.getName() + " removed");
    }


    public Pair<Status_Function,String> createAppointment(int doctorId, int patientId, LocalDateTime start, LocalDateTime end){
        Person p = people.get(patientId);
        Person d = people.get(doctorId);

        if (!(p instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        if (!(d instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
        if (!end.isAfter(start))
            return new Pair<>(Status_Function.ERROR, "end must be after start");
        if (start.isBefore(LocalDateTime.now()))
            return new Pair<>(Status_Function.ERROR, "start is in the past");

 
        Appointment a = new Appointment(doctor, patient, Appointment.Status.SCHEDULED, start, end);
        if(!doctor.addAppointment(a)){
            return new Pair<>(Status_Function.ERROR, "doctor not availiable");
        }
        return new Pair<>(Status_Function.SUCCESS, a.toString());
    }

    public Pair<Status_Function, String> cancelAppointment(int doctorId, LocalDateTime start) {
        Person d = people.get(doctorId);
    
        if (!(d instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
    
        Appointment a = doctor.removeAppointment(start);
        if (a == null)
            return new Pair<>(Status_Function.ERROR, "no appointment at that time");
    
        a.setStatus(Appointment.Status.CANCELLED);
        return new Pair<>(Status_Function.SUCCESS, a.toString());
    }

    public Pair<Status_Function, String> registerVisit(int doctorId, LocalDateTime start){
        Person d = people.get(doctorId);

        if (!(d instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");

        Appointment a = doctor.removeAppointment(start);
        if (a == null) return new Pair<>(Status_Function.ERROR, "no appointment at that time");

        a.setStatus(Appointment.Status.COMPLETED);
        doctor.setInVisit(false);
        completed.push(a);
        a.getPatient().addNewHistory(a);
        a.getPatient().clearVitals();   

        return new Pair<>(Status_Function.SUCCESS, a.toString());
    };

    public ArrayList<Doctor> getAvailableDoctors() {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.isAvailableNow()) result.add(d);
        }
        return result;
    }

    public Pair<Status_Function, String> startVisit(int doctorId, LocalDateTime start) {
        Person d = people.get(doctorId);
        if (!(d instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
        if (doctor.getAppointment(start) == null)
            return new Pair<>(Status_Function.ERROR, "no appointment at that time");
    
        doctor.setInVisit(true);
        return new Pair<>(Status_Function.SUCCESS, "visit started");
    }
    

    public Pair<Status_Function, String> addToWaiting(int patientId, Person.Role specialty) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        if (!isDoctorRole(specialty))
            return new Pair<>(Status_Function.ERROR, "invalid specialty");
        if (waiting.contains(patient))
            return new Pair<>(Status_Function.ERROR, "patient already waiting");
        for (Emergency e : emergencies)
            if (e.patient().equals(patient))
                return new Pair<>(Status_Function.ERROR, "patient already in emergency queue");
    
        patient.setSpecialty(specialty);
        waiting.add(patient);
        return new Pair<>(Status_Function.SUCCESS, patient.getName() + " added to the queue for " + specialty);
    }

    public ArrayList<Patient> getWaitingPatients() {
        return new ArrayList<>(waiting);
    }

    public ArrayList<Appointment> getRecentCompleted(int n) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : completed) {
            if (result.size() == n) break;
            result.add(a);
        }
        return result;
    }

    public Person findById(int id) {
        return people.get(id);
    }           

    public ArrayList<Appointment> getHistory(int patientId) {
        if (!(people.get(patientId) instanceof Patient p)) return null;
        return p.getHistory();
    }

    public ArrayList<Doctor> findDoctorsBySpecialty(Person.Role role) {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.getConcentration() == role) result.add(d);
        }
        return result;
    }

    public ArrayList<Appointment> getTodayAppointments() {
        ArrayList<Appointment> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Doctor d : doctors) {
            for (Appointment a : d.getAppointments()) {
                if (a.getStart().toLocalDate().equals(today)) result.add(a);
            }
        }
        result.sort(Comparator.comparing(Appointment::getStart));
        return result;
    }

    public Pair<Status_Function, String> assignNext(int doctorId) {
        if (!(people.get(doctorId) instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
        if (!doctor.isAvailableNow())
            return new Pair<>(Status_Function.ERROR, "doctor is busy");
    
        Person.Role spec = doctor.getConcentration();
        Patient next = null;
    
        // 1) emergencies first: highest urgency among patients who need this specialty
        ArrayList<Emergency> sorted = new ArrayList<>(emergencies);
        sorted.sort(emergencies.comparator());
        for (Emergency e : sorted) {
            if (e.patient().getSpecialty() == spec) {
                next = e.patient();
                emergencies.remove(e);
                break;
            }
        }
    
        // 2) otherwise the first patient in the normal queue who needs this specialty
        if (next == null) {
            for (Patient p : waiting) {
                if (p.getSpecialty() == spec) {
                    next = p;
                    waiting.remove(p);
                    break;
                }
            }
        }
    
        if (next == null)
            return new Pair<>(Status_Function.ERROR, "nobody is waiting for " + spec);
    
        next.clearSpecialty();
        doctor.startVisit(next);
        doctor.getPatients().add(next);
        return new Pair<>(Status_Function.SUCCESS, doctor.getName() + " is now with " + next.getName());
    }

    public Pair<Status_Function, String> finishCurrentVisit(int doctorId) {
        if (!(people.get(doctorId) instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
    
        Patient patient = doctor.getCurrentPatient();
        if (patient == null)
            return new Pair<>(Status_Function.ERROR, "you are not with a patient right now");
    
        Appointment a = new Appointment(doctor, patient, Appointment.Status.COMPLETED,
                                        doctor.getVisitStart(), LocalDateTime.now());
        patient.addNewHistory(a);
        completed.push(a);
        doctor.endVisit();
        patient.clearVitals();         
    
        return new Pair<>(Status_Function.SUCCESS, a.toString());
    }

    public Pair<Status_Function, String> recordVitals(int patientId, String data) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        patient.setVitals(data);
        return new Pair<>(Status_Function.SUCCESS, "vitals saved for " + patient.getName());
    }
    
    public String getVitals(int patientId) {
        return people.get(patientId) instanceof Patient patient ? patient.getVitals() : null;
    }

    public Pair<Status_Function, String> addEmergency(int patientId, int urgency, Person.Role specialty) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        if (!isDoctorRole(specialty))
            return new Pair<>(Status_Function.ERROR, "invalid specialty");
        for (Emergency e : emergencies)
            if (e.patient().equals(patient))
                return new Pair<>(Status_Function.ERROR, "patient already in emergency queue");
    
        waiting.remove(patient); // escalate if they were in the normal queue
        patient.setSpecialty(specialty);
        emergencies.add(new Emergency(patient, urgency, emergencyCounter++));
        return new Pair<>(Status_Function.SUCCESS,
                patient.getName() + " added as emergency (urgency " + urgency + ", " + specialty + ")");
    }
    
    public ArrayList<Patient> getEmergencyPatients() {
        ArrayList<Emergency> sorted = new ArrayList<>(emergencies);
        sorted.sort(emergencies.comparator());
        ArrayList<Patient> result = new ArrayList<>();
        for (Emergency e : sorted) result.add(e.patient());
        return result;
    }

    public ArrayList<Appointment> getAppointmentsOf(int patientId) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Doctor d : doctors)
            for (Appointment a : d.getAppointments())
                if (a.getPatient().getID() == patientId) result.add(a);
        result.sort(Comparator.comparing(Appointment::getStart));
        return result;
    }

    private static boolean isDoctorRole(Person.Role r) {
        return r == Person.Role.GENERAL || r == Person.Role.PEDIATRIC
            || r == Person.Role.NEURO   || r == Person.Role.RETINA;
    }
}
