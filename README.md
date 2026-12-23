# 🚌 Bus Reservation System

A Java-based Bus Reservation System developed using **Java Swing and MySQL**. The system provides separate Admin and Passenger interfaces to manage bus operations, routes, schedules, seat availability, reservations, and ticket generation.

The application is designed to simplify bus reservation operations through a centralized database and an interactive desktop interface.

---

## 📌 Project Overview

The Bus Reservation System is a desktop-based application that allows administrators to manage bus transportation operations while passengers can search for available trips, select seats, reserve tickets, and manage their bookings.

One of the key features of this system is **intermediate-stop-based booking**, which allows passengers to select their boarding and destination points from different stops along the same route. The system calculates fares according to the distance travelled and supports seat reuse for non-overlapping journey segments.

## ✨ Key Features

### 1. User Authentication
- Separate Admin and Passenger login.
- Passenger registration.
- Password hashing and verification.
- Session management.
- Passenger profile management.
- Password change functionality.

### 2. Admin Dashboard

A centralized dashboard for managing the transportation system.

**Bus Management**
- Add, update, and delete buses.
- Manage bus registration numbers.
- Define bus types and seating capacity.
- Activate or deactivate buses.

**Route and Stop Management**
- Create and manage routes.
- Define source and destination points.
- Add, update, and remove intermediate stops.
- Manage stop sequence, distance, and travel time.

**Schedule Management**
- Create bus schedules.
- Assign buses to routes.
- Manage travel dates and departure times.
- Update and delete schedules.
- Prevent duplicate bus schedules.

**Seat Management**
- View seat availability.
- Block and unblock seats.
- Monitor booked and available seats.

**Fare Management**
- Set fixed fares for routes.
- Calculate fares for different journey segments.
- Display fare combinations between intermediate stops.

**Booking Management**
- View passenger bookings.
- Monitor booking status.
- Manage booking cancellations.

**User Management**
- View registered passengers.
- Search passenger accounts.
- Block and unblock accounts.
- Reset passwords.
- Manage user records.

**Reports and Dashboard Statistics**
- Total buses.
- Active routes.
- Upcoming trips.
- Registered passengers.
- Confirmed and cancelled bookings.
- Seats sold.
- Booking revenue.
- Route-wise revenue reports.

### 3. Passenger Dashboard

**Bus Search**
- Search buses by boarding point and destination.
- Select travel date.
- Filter buses by bus type.
- Sort results by departure time, fare, and available seats.

**Intermediate Stop Selection**
- Select boarding and destination points from available route stops.
- View corresponding departure and arrival times.
- Search trips between intermediate stops.

**Seat Selection**
- Interactive seat selection interface.
- View available and booked seats.
- Select multiple seats.
- Maximum six seats per booking.
- Automatic total fare calculation.

**Booking Management**
- Confirm seat reservations.
- View booking history.
- Cancel eligible bookings.
- View booking details.

**Ticket Management**
- Generate booking tickets.
- Preview tickets.
- Print tickets.
- Download tickets as HTML files.

**Profile Management**
- View and update personal information.
- Change account password.

---

## 💡 Core System Logic

### 1. Intermediate-Stop-Based Booking

The system supports journeys between intermediate stops instead of restricting passengers to the complete route.

For example:

Kathmandu → Naubise → Mugling → Pokhara

A passenger can book:
- Kathmandu to Pokhara.
- Kathmandu to Mugling.
- Naubise to Pokhara.
- Naubise to Mugling.
- Mugling to Pokhara.

The system checks the boarding and destination sequence to ensure that the destination comes after the boarding point.

### 2. Segment-Based Fare Calculation

The system calculates passenger fares according to the actual distance travelled.

**Formula:**

Segment Fare = (Fixed Route Fare × Segment Distance) / Total Route Distance

The calculated amount is rounded to the nearest rupee.

### 3. Segment-Based Seat Availability

The system supports seat reuse when passengers travel on different, non-overlapping sections of the same route.

For example:

- Passenger A books Seat 5 from Kathmandu to Mugling.
- Passenger B can book Seat 5 from Mugling to Pokhara.

The same seat can be assigned to both passengers because their journey segments do not overlap.

### 4. Transaction-Based Booking

The booking process uses database transactions to maintain data consistency.

The system:
- Locks the relevant schedule record.
- Checks seat availability again.
- Validates the selected seats.
- Creates the booking record.
- Assigns seats to the booking.
- Commits the transaction if successful.
- Rolls back changes if an operation fails.

This helps prevent conflicting seat reservations.

### 5. Booking Cancellation

- Passengers can cancel their own eligible bookings.
- Passenger cancellation requires at least 60 minutes before boarding.
- Administrators can cancel confirmed bookings.
- Cancelled bookings are retained in the database for historical records.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Desktop graphical user interface |
| MySQL | Relational database management |
| JDBC | Database connectivity |
| PreparedStatement | Parameterized SQL queries |
| BigDecimal | Accurate monetary calculations |
| PBKDF2WithHmacSHA256 | Password hashing |
| HTML | Ticket generation |

---

## 🏗️ Project Structure

```text
BusReservationSystem/
│
├── src/
│   └── ProjectIV/
│       ├── LoginUI.java
│       ├── RegisterUI.java
│       ├── Dashboard.java
│       ├── PassengerDashboard.java
│       │
│       ├── BusManagement.java
│       ├── RouteManagement.java
│       ├── StopsPanel.java
│       ├── ScheduleManagement.java
│       ├── SeatManagement.java
│       │
│       ├── SearchPanel.java
│       ├── BookingService.java
│       ├── SeatSelectionDialog.java
│       ├── SeatGrid.java
│       ├── MyBookingsPanel.java
│       │
│       ├── FareCalc.java
│       ├── FareManagement.java
│       ├── FareTableDialog.java
│       │
│       ├── BookingManagement.java
│       ├── UserManagement.java
│       ├── ReportsPanel.java
│       ├── ProfilePanel.java
│       │
│       ├── Ticket.java
│       ├── TicketUtil.java
│       │
│       ├── DBConnection.java
│       ├── Db.java
│       ├── PasswordUtil.java
│       ├── Session.java
│       ├── CrudPanel.java
│       ├── UI.java
│       ├── Refreshable.java
│       └── Trip.java
│
├── database/
│   └── (Database setup script)
│   
│
└── README.md
```

---

## ⚙️ Installation and Setup

### Prerequisites

- Java Development Kit (JDK).
- IntelliJ IDEA or another Java IDE.
- MySQL Server.
- MySQL Connector/J.

### Steps to Run

**1. Clone the repository**

```bash
git clone https://github.com/Nimesh-Shrestha/BusReservationSystem.git
```

**2. Open the project**

Open the cloned project in IntelliJ IDEA.

**3. Configure MySQL**

Create the required MySQL database and tables.

Configure the database connection in `DBConnection.java`.

Set the appropriate database URL, username, and password.

**4. Add MySQL Connector/J**

Add the MySQL JDBC driver to the project dependencies.

**5. Run the application**

Execute:

```text
ProjectIV.LoginUI
```

---

## 🔐 Security and Data Integrity

- Password hashing using PBKDF2WithHmacSHA256.
- Prepared statements for parameterized database operations.
- Role-based access through Admin and Passenger sessions.
- Transaction-based booking operations.
- Database constraints for preventing duplicate schedules.
- Booking history preservation through cancellation status updates.

---

## 🎯 Project Objectives

- Develop a centralized bus reservation management system.
- Simplify bus and schedule administration.
- Provide an interactive passenger booking experience.
- Support intermediate-stop-based reservations.
- Automate segment fare calculations.
- Maintain accurate seat availability.
- Improve booking data consistency through database transactions.

---

## 👨‍💻 Developer

**Nimesh Shrestha**

GitHub: [Nimesh-Shrestha](https://github.com/Nimesh-Shrestha)

---

## 📄 Project Status
Completed academic project.

Completed academic project. 

