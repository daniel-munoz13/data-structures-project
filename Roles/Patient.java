package Roles;
import java.util.ArrayList;

import Helpers.Appointment;
import Helpers.IdGenerator;

public class Patient extends Person {
    ArrayList<Appointment> medicalhistory;

    public Patient(IdGenerator id,String name, long phone, int dateOfBirth){
        super(id.nextId(Person.Role.PATIENT),name,phone,dateOfBirth);
        medicalhistory = new ArrayList<>();
        
    }

    public void addNewHistory(Appointment app){
        medicalhistory.add(app);
    }
    
}
