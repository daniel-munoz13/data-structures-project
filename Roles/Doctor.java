package Roles;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.TreeMap;

import Helpers.Appointment;
import Helpers.IdGenerator;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;

public class Doctor extends Person {
    Role concentration;
    Set<Patient> patients;
    TreeMap<LocalDateTime,Appointment> appointments;
    private boolean inVisit = false;
    private Patient currentPatient;
    private LocalDateTime visitStart;

    public Doctor(IdGenerator id,String name, long phone, int dateOfBirth, Role concentration){
        super(id.nextId(concentration),name,phone,dateOfBirth);
        this.concentration = concentration;
        this.patients = new HashSet<>();
        this.appointments = new TreeMap<>();
        
    }

    /**
     * Checks if the doctor is free from any appointment after the start or before the end.
     *
     * @param start     when the checking begins
     * @param end       when the ends ends
     * @return if its free
     */
    boolean isFree(LocalDateTime start, LocalDateTime end){
        // latest appointment that starts at or before the new start
        Map.Entry<LocalDateTime, Appointment> before = appointments.floorEntry(start);
        // earliest appointment that starts at or after the new start
        Map.Entry<LocalDateTime, Appointment> after = appointments.ceilingEntry(start);

        if (before != null && before.getValue().getEnd().isAfter(start)) return false; //if before is after the start
        if (after != null && after.getKey().isBefore(end)) return false; // if after is before the end
        return true;
    }

    /**
     * Adds a appointment to the doctors schedule.
     *
     * @param app     the appointment to add
     * @return        if the doctors is NOT  availiable, return false.
    */
    public boolean addAppointment(Appointment app){
        if (!isFree(app.getStart(), app.getEnd())){
            return false;
        }
        patients.add(app.getPatient());
        this.appointments.put(app.getStart(), app);
        return true;
    }

    public Appointment removeAppointment(LocalDateTime start) {
        return appointments.remove(start);
    }

    public boolean isInAppointmentAt(LocalDateTime moment) {
        Map.Entry<LocalDateTime, Appointment> e = appointments.floorEntry(moment);
        return e != null && e.getValue().getEnd().isAfter(moment);
    }

    public Appointment getAppointment(LocalDateTime start){
        return appointments.get(start);
    }

    public Collection<Appointment> getAppointments() {
        return appointments.values();
    }

    public Set<Patient> getPatients() {
        return patients;
    }

    public boolean isAvailableNow() {
        return !inVisit && !isInAppointmentAt(LocalDateTime.now());
    }
    
    public void setInVisit(boolean v) { inVisit = v; }

    public Role getConcentration(){return this.concentration;}

    public void startVisit(Patient p) {
        currentPatient = p;
        visitStart = LocalDateTime.now();
        inVisit = true;
    }
    
    public Patient getCurrentPatient() { return currentPatient; }
    public LocalDateTime getVisitStart() { return visitStart; }

    public void endVisit() {
        currentPatient = null;
        visitStart = null;
        inVisit = false;
    }



    
}
