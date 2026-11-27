import Roles.*;
import Helpers.*;

import java.time.LocalDateTime;
import java.util.HashMap;

public class MedicalOffice {
    private final IdGenerator gen = new IdGenerator();
    private final HashMap<Integer,Person> people = new HashMap<>();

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

        return p.getID();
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
        return new Pair<>(Status_Function.SUCCESS, "cancelled: " + a);
    }

    
}
