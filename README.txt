===============================================
   RTU EVENT SCHEDULING SYSTEM - README
===============================================

I. SYSTEM OVERVIEW
- A Java-based desktop application for managing venue bookings
- Uses text files (.txt) for data storage (no database required)
- Developed in Visual Studio Code

II. FILES INCLUDED
1. Main Program Files:
   - MainMenu1.java         (Login interface)
   - MainMenu2.java         (Main application)
   - EventSchedulingFormPanel.java (Booking form)
   - EventRequestTablePanel.java   (Admin approvals)
   - CalendarPanel.java     (Schedule viewer)

2. Data Files:
   - users.txt              (Login credentials)
   - requests.txt           (Event records)

III. INSTALLATION
1. REQUIREMENTS:
   - Windows 10/11
   - Java Runtime Environment (JRE) 8+
   - Visual Studio Code (for development)

2. SETUP INSTRUCTIONS:
   a. Copy all files to a folder on your computer
   b. Open VS Code and import the project folder
   c. Compile and run MainMenu1.java to start

IV. USER ACCOUNTS
1. Default Admin Account:
   Username: admin
   Password: admin123

2. Student Accounts:
   - Register via Sign Up button
   - Or add manually to users.txt in format:
     username:password:student

V. DATA BACKUP
- Regularly backup these files:
  - users.txt
  - requests.txt
  - config.txt

VI. TROUBLESHOOTING
1. Common Issues:
   - File permission errors: Run as Administrator
   - Missing data: Check file paths in config.txt
   - Login failures: Verify users.txt format

2. Support Contact:
   IT Support Team
   Rizal Technological University
   Email: it-support@rtu.edu.ph

VII. DISCLAIMER
- This is a student-developed system
- For academic use only
- Not for production deployment

===============================================
   END OF FILE
===============================================