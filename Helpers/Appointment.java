package Helpers;
import java.time.LocalDateTime;

import Roles.Doctor;
import Roles.Patient;


public class Appointment {
    public enum Status { SCHEDULED, COMPLETED, CANCELLED }

    Doctor doctorInCharge;
    Patient patient;
    Status status;
    LocalDateTime start;
    LocalDateTime end;

    public Appointment(Doctor doctor, Patient patient, Status status, LocalDateTime start, LocalDateTime end){
        this.doctorInCharge = doctor;
        this.patient = patient;
        this.status = status;
        this.start = start;
        this.end = end;
    }

    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctorInCharge; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }


    @Override
    public String toString() {
        return start + "-" + end + " | Dr. " + doctorInCharge.getName() + " | " + patient.getName() + " | " + status;
    }

    
}
