package Roles;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.TreeMap;

import Helpers.Appointment;
import Helpers.IdGenerator;


import java.util.HashSet;
import java.util.Map;

public class Doctor extends Person {
    Role concentration;
    Set<Person> patients;
    TreeMap<LocalDateTime,Appointment> appointments;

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
        Map.Entry<LocalDateTime, Appointment> before = appointments.floorEntry(end); //the apointment before the end
        Map.Entry<LocalDateTime, Appointment> after  = appointments.ceilingEntry(start); // the apointment after the start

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
        this.appointments.put(app.getStart(), app);
        return true;
    }

    public Appointment removeAppointment(LocalDateTime start) {
        return appointments.remove(start);
    }



    
}
