import Roles.*;
import Helpers.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;

public class MedicalOffice {
    private final IdGenerator gen = new IdGenerator();
    final HashMap<Integer,Person> people = new HashMap<>();
    private final ArrayList<Doctor> doctors = new ArrayList<>();
    private final Deque<Appointment> completed = new ArrayDeque<>();  
    private final PatientQueues queues = new PatientQueues();

    public enum Status_Function { SUCCESS, ERROR }

    public record Pair<K, V>(K key, V value) {}

    /**
     * Creates a person with their info and role, and puts them on to the directory.
     *
     * @param role the role the person takes (could be PATIENT, NURSE, SECRETARY, or the various doctor postions)
     * @param name the name of the person
     * @param phone the phone number of the person
     * @param dob the date of birth of the person (format MMDDYY)
     * @return the id the entry of the person.
     */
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

    /**
     * Removes a employee (DOCTOR, SECRETARY, NURSE) from the directory.
     *
     * @param id the id of the employeed wanted to remove
     * @return SUCCESS if the person got removed, and ERROR if the employee was not found, or if it was a doctor, had pending appointments or a patient.
     */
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

    /**
     * Finds the person in the directory
     *
     * @param id the id of person wanted
     * @return the person wanted, if not found then null.
     */
    public Person findById(int id) {
        return people.get(id);
    }          

    /**
     * Creates a appointment.
     *
     * @param doctorId  the doctor assigned to the appointment
     * @param patientId the patient of the appointment
     * @param start     the time of start of the appointment
     * @param end       the ending time of the appointment
     * @return SUCCESS if the appointment got made, and ERROR if the doctor is not availiable at that time, the ending or start hours have some error, or if the doctor or patient was not found on the directory.
     */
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

    /**
     * Cancels a appointment.
     *
     * @param doctorId  the doctor assigned to the appointment
     * @param start     the time of start of the appointment
     * @return SUCCESS if the appointment got cancelled, and ERROR if the doctor or appointment was not found,
     */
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

    /**
     * Gets all recent n appointments .
     *
     * @param n  the ammount of recent appointment wanted
     * @return a list of the n amount of recent appointments.
     */
    public ArrayList<Appointment> getRecentCompleted(int n) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : completed) {
            if (result.size() == n) break;
            result.add(a);
        }
        return result;
    }

    /**
     * Gets the appointments for now to onwards.
     *
     * @return a list of the appointments that start now to onwards.  
     */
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

    /**
     * Register a appointment, when a appointment ends (done manually). It get recorded on the patient history.
     *
     * @param doctorId  the doctor assigned to the appointment
     * @param start     the time of start of the appointment
     * @return SUCCESS if the appointment got recorded, and ERROR if the doctor or appointment was not found,
     */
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

     /**
     * Gets all doctors who arent in a appointment or with a walk-in.
     *
     * @return A list of the doctors availiable,
     */
    public ArrayList<Doctor> getAvailableDoctors() {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.isAvailableNow()) result.add(d);
        }
        return result;
    }

    /**
     * Starts a appointment
     *
     * @param doctorId  the doctor assigned to the appointment
     * @param start     the time of start of the appointment
     * @return SUCCESS if the appointment got started, and ERROR if the doctor or appointment was not found,
     */
    public Pair<Status_Function, String> startVisit(int doctorId, LocalDateTime start) {
        Person d = people.get(doctorId);
        if (!(d instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
        if (doctor.getAppointment(start) == null)
            return new Pair<>(Status_Function.ERROR, "no appointment at that time");
    
        doctor.setInVisit(true);
        return new Pair<>(Status_Function.SUCCESS, "visit started");
    }

    /**
     * Finish a visti
     *
     * @param doctorId  the doctor assigned to the appointment
     * @return SUCCESS if the appointment got ended and recorded, and ERROR if the doctor wasnt found, or the doctor wasnt with a patient,
     */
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
    
     /**
     * Adds a patient to the walk-in regular queue.
     *
     * @param patientId  the patient who is wanted to join
     * @param specialty  the specialty needed
     * @return SUCCESS if the patient got added to the queue, and ERROR if the doctor or appointment was not found, if the speciality wasnt valid, if the patient was already waiting or is on the emergency queue.
     */
    public Pair<Status_Function, String> addToWaiting(int patientId, Person.Role specialty) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        if (!isDoctorRole(specialty))
            return new Pair<>(Status_Function.ERROR, "invalid specialty");
        if (queues.isWaiting(patient))
            return new Pair<>(Status_Function.ERROR, "patient already waiting");
        if (queues.isInEmergency(patient))
            return new Pair<>(Status_Function.ERROR, "patient already in emergency queue");
    
        patient.setSpecialty(specialty);
        queues.addWaiting(patient);
        return new Pair<>(Status_Function.SUCCESS, patient.getName() + " added to the queue for " + specialty);
    }

     /**
     * Adds a patient to the walk-in emergency queue.
     *
     * @param patientId  the patient who is wanted to join
     * @param urgency    the number quantifing the amount of urgency (1-10)
     * @param specialty  the specialty needed
     * @return SUCCESS if the patient got added to the queue, and ERROR if the doctor or appointment was not found, if the speciality wasnt valid or if the patient was already waiting.
     */
    public Pair<Status_Function, String> addEmergency(int patientId, int urgency, Person.Role specialty) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        if (!isDoctorRole(specialty))
            return new Pair<>(Status_Function.ERROR, "invalid specialty");
        if (queues.isInEmergency(patient))
            return new Pair<>(Status_Function.ERROR, "patient already in emergency queue");
    
        patient.setSpecialty(specialty);
        queues.addEmergency(patient, urgency);
        return new Pair<>(Status_Function.SUCCESS,
                patient.getName() + " added as emergency (urgency " + urgency + ", " + specialty + ")");
    }

    /**
     * Gets all the waiting regular patients.
     *
     * @return A list of the waiting regular patients,
     */
    public ArrayList<Patient> getWaitingPatients()   { return queues.getWaiting(); }

    public ArrayList<Appointment> getHistory(int patientId) {
        if (!(people.get(patientId) instanceof Patient p)) return null;
        return p.getHistory();
    }

    /**
     * Gets all the waiting emergency patients.
     *
     * @return A list of the waiting emergency patients,
     */
    public ArrayList<Patient> getEmergencyPatients() { return queues.getEmergencies(); }

    public ArrayList<Doctor> findDoctorsBySpecialty(Person.Role role) {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.getConcentration() == role) result.add(d);
        }
        return result;
    }

    /**
     * Get next patient in line
     *
     * @param doctorId  the doctor who wants the next patient
     * @return SUCCESS if the doctor got a patient assign, and ERROR if the doctor wasnt found, the doctor was busy, or no one is waiting.
     */
    public Pair<Status_Function, String> assignNext(int doctorId) {
        if (!(people.get(doctorId) instanceof Doctor doctor))
            return new Pair<>(Status_Function.ERROR, "doctor not found");
        if (!doctor.isAvailableNow())
            return new Pair<>(Status_Function.ERROR, "doctor is busy");
    
        Person.Role spec = doctor.getConcentration();
        Patient next = queues.pollNextFor(spec);
        if (next == null)
            return new Pair<>(Status_Function.ERROR, "nobody is waiting for " + spec);
    
        next.clearSpecialty();
        doctor.startVisit(next);
        doctor.getPatients().add(next);
        return new Pair<>(Status_Function.SUCCESS, doctor.getName() + " is now with " + next.getName());
    }

    /**
     * Records the vitals of the patient
     *
     * @param patientId the patient who vitals got recorded
     * @param data      the vitals wanted to record
     * @return SUCCESS if the vitals got recorded, and ERROR if the patient wasnt found.
     */
    public Pair<Status_Function, String> recordVitals(int patientId, String data) {
        if (!(people.get(patientId) instanceof Patient patient))
            return new Pair<>(Status_Function.ERROR, "patient not found");
        patient.setVitals(data);
        return new Pair<>(Status_Function.SUCCESS, "vitals saved for " + patient.getName());
    }
    
    /**
     * Gets the vitals of a patient
     *
     * @param patientId the patient who vitals we want
     * @return the vitals who are wanted, and null if the patient wasnt found or vitals was not recorded.
     */
    public String getVitals(int patientId) {
        return people.get(patientId) instanceof Patient patient ? patient.getVitals() : null;
    }

    /**
     * Gets the vitals of a patient
     *
     * @param patientId the patient who vitals we want
     * @return the vitals who are wanted, and null if the patient wasnt found or vitals was not recorded.
     */
    public ArrayList<Appointment> getAppointmentsOf(int patientId) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Doctor d : doctors)
            for (Appointment a : d.getAppointments())
                if (a.getPatient().getID() == patientId) result.add(a);
        result.sort(Comparator.comparing(Appointment::getStart));
        return result;
    }

     /**
     * Checks if the role is valid
     *
     * @param r the role who we want validate it
     * @return  true if its valid, false if not.
     */
    private static boolean isDoctorRole(Person.Role r) {
        return r == Person.Role.GENERAL || r == Person.Role.PEDIATRIC
            || r == Person.Role.NEURO   || r == Person.Role.RETINA;
    }
}
