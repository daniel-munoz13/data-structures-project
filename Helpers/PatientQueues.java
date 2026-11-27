package Helpers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

import Roles.Patient;
import Roles.Person;
import Roles.Person.Role;

/**
 * Holds one waiting queue (FIFO) and one emergency queue (priority) per specialty,
 * so a doctor only ever looks at the lines for their own specialty.
 */
public class PatientQueues {
    private record Emergency(Patient patient, int urgency, long order) {}

    private static final Comparator<Emergency> BY_URGENCY =
            Comparator.comparingInt(Emergency::urgency).reversed()   // highest urgency first
                    .thenComparingLong(Emergency::order);            // ties: first come, first served

    private final HashMap<Role, Queue<Patient>> waiting = new HashMap<>();
    private final HashMap<Role, PriorityQueue<Emergency>> emergencies = new HashMap<>();
    private long emergencyCounter = 0;

    private static final Role[] SPECIALTIES = { Role.GENERAL, Role.PEDIATRIC, Role.NEURO, Role.RETINA };

    public PatientQueues() {
        for (Role r : SPECIALTIES) {
            waiting.put(r, new LinkedList<>());
            emergencies.put(r, new PriorityQueue<>(BY_URGENCY));
        }
    }

    public boolean isWaiting(Patient p) {
        for (Queue<Patient> line : waiting.values())
            if (line.contains(p)) return true;
        return false;
    }

    public boolean isInEmergency(Patient p) {
        for (PriorityQueue<Emergency> line : emergencies.values())
            for (Emergency e : line)
                if (e.patient().equals(p)) return true;
        return false;
    }

    public void addWaiting(Patient p) {
        waiting.get(p.getSpecialty()).add(p);
    }

    /** Adds to the emergency queue of the patient's specialty; removes the patient from any waiting line. */
    public void addEmergency(Patient p, int urgency) {
        for (Queue<Patient> line : waiting.values()) line.remove(p);
        emergencies.get(p.getSpecialty()).add(new Emergency(p, urgency, emergencyCounter++));
    }

    /**
     * Removes and returns the next patient for a specialty: emergencies first
     * (highest urgency), then the normal queue (FIFO). Returns null if nobody is waiting.
     */
    public Patient pollNextFor(Person.Role specialty) {
        Emergency e = emergencies.get(specialty).poll();
        if (e != null) return e.patient();
        return waiting.get(specialty).poll();
    }

    /** Everyone in the waiting lines, grouped by specialty, in arrival order within each. */
    public ArrayList<Patient> getWaiting() {
        ArrayList<Patient> result = new ArrayList<>();
        for (Role r : SPECIALTIES)
            result.addAll(waiting.get(r));
        return result;
    }

    /** All emergency patients ordered by priority. */
    public ArrayList<Patient> getEmergencies() {
        ArrayList<Emergency> all = new ArrayList<>();
        for (PriorityQueue<Emergency> line : emergencies.values()) all.addAll(line);
        all.sort(BY_URGENCY);
        ArrayList<Patient> result = new ArrayList<>();
        for (Emergency e : all) result.add(e.patient());
        return result;
    }
}
