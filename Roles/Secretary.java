package Roles;
import Helpers.IdGenerator;

public class Secretary extends Employee{
    public Secretary(IdGenerator id,String name, long phone, int dateOfBirth){
        super(id,name,phone,dateOfBirth, Role.SECRETARY);

    }

}