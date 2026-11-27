package Roles;
import Helpers.IdGenerator;

public class Nurse extends Employee{
    public Nurse(IdGenerator id,String name, long phone, int dateOfBirth){
        super(id,name,phone,dateOfBirth, Role.SECRETARY);

    }

}