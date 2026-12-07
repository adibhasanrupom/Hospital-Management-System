# Hospital Management System

This is our OOP lab project (CSE 222, Daffodil International University).
We made it with Java, Spring Boot, HTML/CSS and H2 database.

## Developers

- Md Adip Hasan Rupom - ID: 252-15-082 
- Md Redwan Ahmed Anik - ID: 252-15-345
- Mustafizur Rahman - ID: 252-15-344
- Khalid Hasan Hasib - ID: 252-15-369

Supervisor: Pranto Protim Choudhury, Lecturer

## How to run

1. Install JDK 17 or above and open this folder in VS Code.
2. Open `src/main/java/com/hospital/HospitalApplication.java` and click Run
   (or type `mvn spring-boot:run` in the terminal).
3. Open http://localhost:8080 in the browser.

## Login

Admin: username `admin` and password `admin123`

Patient: register a new account from the register page, then login.

## What it can do

Admin: add, see, edit and delete departments, doctors, patients, appointments and bills.

Patient: register, login, book an appointment, edit or cancel it (only when it is pending),
see own bills and pay them (cash, card or mobile), edit own profile.

## Folders

- model - classes like Person, Admin, Doctor, Patient, Appointment, Bill
- repository - save and find data from the database
- controller - handles the requests from the browser
- payment - Cash, Card and Mobile payment classes
- config - login check and the first data
- resources/templates - html pages
- resources/static/css - css file

## Database 

Data is saved in the `data` folder, so it stays after restart.
To see the tables open http://localhost:8080/h2-console and use
JDBC URL `jdbc:h2:file:./data/hospitaldb`, user `sa`, and keep the password empty.
