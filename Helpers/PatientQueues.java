package Helpers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

import Roles.Patient;
import Roles.Person;

/** Holds the normal waiting queue (FIFO) and the emergency queue (priority). */
public class PatientQueues {
    private record Emergency(Patient patient, int urgency, long order) {}

    private final Queue<Patient> waiting = new LinkedList<>();
    private final PriorityQueue<Emergency> emergencies = new PriorityQueue<>(
            Comparator.comparingInt(Emergency::urgency).reversed()   // highest urgency first
                    .thenComparingLong(Emergency::order));           // ties: first come, first served
    private long emergencyCounter = 0;

    public boolean isWaiting(Patient p) {
        return waiting.contains(p);
    }

    public boolean isInEmergency(Patient p) {
        for (Emergency e : emergencies)
            if (e.patient().equals(p)) return true;
        return false;
    }

    public void addWaiting(Patient p) {
        waiting.add(p);
    }

    /** Adds to the emergency queue; removes the patient from the normal queue if present. */
    public void addEmergency(Patient p, int urgency) {
        waiting.remove(p);
        emergencies.add(new Emergency(p, urgency, emergencyCounter++));
    }

    /**
     * Removes and returns the next patient for a specialty: emergencies first
     * (highest urgency), then the normal queue (FIFO). Returns null if nobody matches.
     */
    public Patient pollNextFor(Person.Role specialty) {
        ArrayList<Emergency> sorted = new ArrayList<>(emergencies);
        sorted.sort(emergencies.comparator());
        for (Emergency e : sorted) {
            if (e.patient().getSpecialty() == specialty) {
                emergencies.remove(e);
                return e.patient();
            }
        }
        for (Patient p : waiting) {
            if (p.getSpecialty() == specialty) {
                waiting.remove(p);
                return p;
            }
        }
        return null;
    }

    public ArrayList<Patient> getWaiting() {
        return new ArrayList<>(waiting);
    }

    /** Emergency patients ordered by priority. */
    public ArrayList<Patient> getEmergencies() {
        ArrayList<Emergency> sorted = new ArrayList<>(emergencies);
        sorted.sort(emergencies.comparator());
        ArrayList<Patient> result = new ArrayList<>();
        for (Emergency e : sorted) result.add(e.patient());
        return result;
    }
}