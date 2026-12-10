# Vehicle Rental Management System

A menu-driven, console-based Java project that demonstrates object-oriented programming through a simple vehicle rental workflow.

## Features

### Customer management
- Register customers with a unique customer ID.
- View registered customers.
- Prevent duplicate customer IDs during the current run.

### Vehicle management
- Display available and rented vehicles.
- Add cars and bikes through the admin menu.
- Search for a vehicle by ID.
- Update the daily rental price.
- Remove a vehicle only when it is not currently rented.
- Prevent duplicate vehicle IDs during the current run.

### Rental and booking
- Book a car or bike for a chosen number of days.
- Check customer ID, vehicle ID, and vehicle availability before booking.
- Calculate rental cost using the daily rate and number of days.
- View booking history during the current run.

### Return and billing
- Return a vehicle using its booking ID.
- Mark the vehicle as available again.
- Display the booking details as a return bill.
- Prevent the same booking from being returned twice.

### File handling
- Append customer, booking, return, vehicle-addition, and vehicle-removal records to text files.
- View saved customer, booking, and return records from the main menu.

### Multithreading demonstration
- Start two booking threads that attempt to book the same vehicle.
- Use a synchronized booking method so only one thread can successfully book that vehicle.

## Admin demo login

Use these credentials when selecting **9. Admin login**:

- Username: `admin`
- Password: `admin123`

These are fixed demonstration credentials for this academic console project, not production-grade authentication.

## Java concepts demonstrated

- Classes and objects
- Constructors
- Encapsulation using private fields and getter methods
- Inheritance (`Car` and `Bike` extend `Vehicle`)
- Abstraction through the abstract `Vehicle` class
- Method overriding
- ArrayList collection
- Conditional statements, loops, and switch-case
- Input validation and exception handling
- File handling using `FileReader`, `FileWriter`, `BufferedReader`, and `BufferedWriter`
- Multithreading by extending the `Thread` class
- Synchronization using the `synchronized` keyword

## Project structure

```
vehiclerental/
├── src/
│   ├── Admin.java
│   ├── Bike.java
│   ├── Booking.java
│   ├── BookingThread.java
│   ├── Car.java
│   ├── Customer.java
│   ├── FileManager.java
│   ├── Main.java
│   ├── RentalService.java
│   └── Vehicle.java
└── README.md
```

## Requirements

- Java Development Kit (JDK) installed
- A terminal or Java IDE such as IntelliJ IDEA, Eclipse, or VS Code

## How to compile and run

Open a terminal in the project root directory and run:

```bash
javac src/*.java
java -cp src Main
```

## Main menu

1. View vehicles
2. Register customer
3. View customers
4. Book a vehicle
5. View booking history
6. Return a vehicle
7. View saved records
8. Test simultaneous booking
9. Admin login
0. Exit

## Files created while running

The program appends records to these text files in the directory from which it is launched:

- `customers.txt`
- `bookings.txt`
- `returns.txt`
- `vehicles.txt`
- `vehicle-removals.txt`

## Current project limitations

- Customer, vehicle, and booking objects are held in memory while the program is running.
- Text files are used to save activity records, but the program does not reload those records into objects when it starts again.
- The admin username and password are hardcoded for demonstration.
- This is an academic console application; it does not use a database or a graphical user interface.
