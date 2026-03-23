# Student Result Management System (Mini Project)

This mini project is a simple, beginner-friendly **Student Result Management System**.
It uses a **Java backend** to calculate results (total, average, percentage, grade) and an
**HTML/CSS/JavaScript frontend** to let users enter student details and subject marks.

## Resume Description (Short)
Built a Student Result Management System using **Java** (REST-style API + file storage) and **HTML/CSS/JavaScript** for the UI. Implemented validation and automatic calculation of **total, average, percentage, and grade**, and displayed results in a clean dashboard format.

## Features
- Store student details: **name, roll number, class**
- Add multiple subjects with **marks per subject**
- Validations:
  - marks must be provided
  - marks must be between **0 and 100**
  - subject names cannot be empty
- Automatically calculates:
  - **Total marks**
  - **Average**
  - **Percentage**
  - **Grade** (based on percentage)
- Display final result in a neat and readable UI
- Load a saved student result by **roll number**
- Persists data to `data/students.txt` so results remain after restart

## Tech Stack
- Backend: Java (built-in `HttpServer`) with simple JSON building
- Frontend: HTML, CSS, JavaScript
- Build/Run: Plain `javac` (via `run.ps1`)

## Steps to Run
1. Make sure you have **Java 17** installed.
2. Open PowerShell in this project folder: `StudentResultManagementSystem`
3. Run the project:
   ```powershell
   .\run.ps1
   ```
4. Open in your browser:
   - `http://localhost:8080`

## Notes
- Data is stored in a local file at: `data/students.txt`
- Port used by default: `8080`

