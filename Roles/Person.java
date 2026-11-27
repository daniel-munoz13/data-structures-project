package Roles;
public abstract class Person {

    public static enum Role {
        GENERAL(10), PEDIATRIC(20), NEURO(30), RETINA(40),
        NURSE(50), SECRETARY(60), PATIENT(70);

        public final int prefix;
        Role(int prefix) { this.prefix = prefix; }

        public static Role fromPrefix(int prefix) {
            for (Role r : values()) {
                if (r.prefix == prefix) return r;
            }
            return null; // unknown prefix
        }
    }

    public record Pair<K, V>(K key, V value) {}

    int id;
    String name;
    long phone;
    int dateOfBirth;

    Person(int id,String name,long phone, int dateOfBirth){
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
    }

    public int getID(){return this.id;}
    public String getName(){return this.name;}
}
