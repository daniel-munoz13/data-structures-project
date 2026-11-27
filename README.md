# Medical Office Management System

## 1. What the system does

The office has four types of ophthalmologists (General, Pediatric, Neuro-ophthalmologist, Retinologist), plus nurses, secretaries and patients. The system lets each role log in with an ID and do their part of the typical visit flow:

```
Patient arrives → Secretary registers them → Joins the waiting queue
→ A doctor becomes available → Next patient is selected
→ Nurse takes vital signs → Doctor sees the patient
→ Visit is registered in the history → Patient leaves
```

Patients are matched to a doctor of the **specialty they need**: a general doctor will never be assigned a patient waiting for a pediatric doctor.

## 2. Requirements and the data structure chosen

| Requirement | Data structure | Where | Why |
|---|---|---|---|
| Add / remove doctors easily | `ArrayList<Doctor>` | `MedicalOffice` | Simple to iterate, add and remove |
| Find employees and patients by ID | `HashMap<Integer, Person>` | `MedicalOffice` | O(1) lookup |
| Patients waiting (first-in, first-out) | `HashMap<Role, Queue>` (`LinkedList`) | `PatientQueues` | One FIFO line per specialty |
| Emergency patients (highest priority first) | `HashMap<Role, PriorityQueue>` | `PatientQueues` | One priority queue per specialty; highest urgency first, ties go to whoever arrived first |
| Patient medical history (order of visits) | `ArrayList<Appointment>` | `Patient` | Keeps visits in the order they happened |
| Doctor's patients (no duplicates) | `HashSet<Patient>` | `Doctor` | A set never stores the same patient twice |
| Appointments (easy to view, check availability) | `TreeMap<LocalDateTime, Appointment>` | `Doctor` | Sorted by start time; `floorEntry` / `ceilingEntry` detect overlaps quickly |
| Available doctors | `isAvailableNow()` over the doctor list | `MedicalOffice` / `Doctor` | A doctor is free if not in a visit and not inside an appointment now |
| Recently completed appointments | `Deque` (`ArrayDeque`) | `MedicalOffice` | `push` to the front, so the newest come first |

## 3. Project structure

```
.
├── Main.java               Console menus (login, one menu per role, demo data)
├── MedicalOffice.java      Core logic: people directory, appointments, visits, vitals
├── Helpers/
│   ├── Appointment.java    An appointment (doctor, patient, status, start, end)
│   ├── IdGenerator.java    Creates unique IDs with a prefix per role
│   └── PatientQueues.java  A waiting queue and an emergency priority queue for each specialty
└── Roles/
    ├── Person.java         Base class + Role enum (GENERAL, PEDIATRIC, NEURO, RETINA, NURSE, SECRETARY, PATIENT)
    ├── Employee.java       Base class for staff
    ├── Doctor.java         Schedule (TreeMap), patients (HashSet), current visit
    ├── Nurse.java
    ├── Secretary.java
    └── Patient.java        Medical history, vitals, specialty needed
```

### IDs

IDs have 6 digits: **role prefix + sequence number**.

| Role | Prefix | Example |
|---|---|---|
| General doctor | 10 | 100001 |
| Pediatric doctor | 20 | 200001 |
| Neuro-ophthalmologist | 30 | 300001 |
| Retinologist | 40 | 400001 |
| Nurse | 50 | 500001 |
| Secretary | 60 | 600001 |
| Patient | 70 | 700001 |

## 4. How to compile and run

Requires **Java 17 or newer** (uses records, text blocks and pattern matching).

From the project root:

```bash
javac Helpers/*.java Roles/*.java *.java
java main
```

### Quick start with demo data

On first launch the program asks:

```
Load demo data? (Y = yes, N = create the first secretary manually):
```

Answer **Y** and it creates 4 doctors (one per specialty), 1 nurse, 1 secretary and 5 patients, adds two appointments, and puts patients in the waiting and emergency queues. The IDs to log in with are printed on screen. Data is lost when the program closes.

## 5. Menus by role

Log in from the start screen by choosing a role (`D`, `N`, `S`, `P`) and entering your ID.

**Secretary**

| # | Option |
|---|---|
| 1 | Register a new person (patient, nurse, secretary or doctor) |
| 2 | Schedule appointment |
| 3 | Cancel appointment |
| 4 | Add patient to the waiting queue (choose specialty) |
| 5 | Add emergency patient (choose urgency and specialty) |
| 6 | Show emergency and waiting patients |
| 7 | Show available doctors |
| 8 | Find doctors by specialty |
| 9 | Show today's appointments |
| 10 | Show patient history |
| 11 | Remove an employee |
| 12 | Show recently completed visits |

**Doctor**

| # | Option |
|---|---|
| 1 | Check a patient's history |
| 2 | Call next patient (emergencies first, matching my specialty); shows the vitals the nurse recorded |
| 3 | Show my appointments |
| 4 | Start a scheduled appointment |
| 5 | Finish the current visit and register it |

**Nurse**

| # | Option |
|---|---|
| 1 | Show emergency and waiting patients |
| 2 | Record a patient's vital signs |
| 3 | Show a patient's vital signs |
| 4 | Show available doctors |

**Patient**

| # | Option |
|---|---|
| 1 | My visit history |
| 2 | My upcoming appointments |
| 3 | I have arrived (join the waiting queue) |

Dates are entered as `yyyy-MM-dd HH:mm` (for example `2026-12-01 09:30`). Date of birth is entered as `MMDDYY`.

## 6. Design notes

- **Pair / Status_Function:** operations return a `Pair<Status_Function, String>` (SUCCESS or ERROR plus a message), so the menus never deal with exceptions for normal errors like "doctor not available".
- **Emergency tie-break:** each emergency gets an arrival counter, so patients with equal urgency are served in arrival order.
- **Specialty matching:** each specialty has its own waiting queue and emergency queue, so `PatientQueues.pollNextFor(specialty)` just polls that specialty's emergency queue, and if it is empty, its waiting queue.
- **Vitals** are stored in `Patient` and cleared when the visit ends, so old values never show up in a later visit.
- **Walk-in vs scheduled visits:** walk-ins come from the queue (`assignNext` → `finishCurrentVisit`); scheduled ones go through `startVisit` → `registerVisit`.
