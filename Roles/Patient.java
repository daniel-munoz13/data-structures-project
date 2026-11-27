package Roles;
import java.util.ArrayList;

import Helpers.Appointment;
import Helpers.IdGenerator;

public class Patient extends Person {
    ArrayList<Appointment> medicalhistory;
    private String vitals;
    private Role specialty;

    public Patient(IdGenerator id,String name, long phone, int dateOfBirth){
        super(id.nextId(Person.Role.PATIENT),name,phone,dateOfBirth);
        medicalhistory = new ArrayList<>();
        
    }

    public void addNewHistory(Appointment app){
        medicalhistory.add(app);
    }

    public ArrayList<Appointment> getHistory() {
        return medicalhistory;
    }

    public String getVitals() { return vitals; }
    public void setVitals(String vitals) { this.vitals = vitals; }
    public void clearVitals() { this.vitals = null; }
    

    public Role getSpecialty() { return specialty; }
    public void setSpecialty(Role specialty) { this.specialty = specialty; }
    public void clearSpecialty() { this.specialty = null; }
}
