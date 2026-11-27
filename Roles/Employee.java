package Roles;
import Helpers.IdGenerator;

public abstract class Employee extends Person {
    Role concetrationRole;

    public Employee(IdGenerator id,String name, long phone, int dateOfBirth, Role concentration){
        super(id.nextId(concentration),name,phone,dateOfBirth);
        this.concetrationRole = concentration;
    }
}
