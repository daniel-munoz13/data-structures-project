package Helpers;
import java.util.HashMap;

import Roles.Person;

public class IdGenerator {
    private static final int MAX_PER_ROLE = 9999;
    private final HashMap<Person.Role, Integer> counters = new HashMap<>();

    public IdGenerator() {
        for (Person.Role r : Person.Role.values()) {
            counters.put(r, 0);
        }
    }

    public int nextId(Person.Role role) {
        int next = counters.get(role) + 1;
        if (next > MAX_PER_ROLE) {
            throw new IllegalStateException("No more IDs for " + role);
        }
        counters.put(role, next);
        return role.prefix * 10000 + next;
    }

    public static Person.Role getRole(int id) {
        return Person.Role.fromPrefix(id / 10000);
    }

    public static boolean isValid(int id) {
        return id >= 100000 && getRole(id) != null;
    }

    public static String format(int id) {
        return String.format("%06d", id);
    }
} 
