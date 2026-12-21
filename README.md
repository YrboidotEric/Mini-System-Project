# Mini-System-Project
RTU FairSpace is a Java Swing desktop event-scheduling and venue-booking system for Rizal Technological University, featuring role-based Admin/Student logins, multi-step booking forms, approval logs, and an interactive calendar with flat-file


# RTU FairSpace — School Event Scheduling System

A Java Swing desktop application built for **Rizal Technological University (RTU)** to manage stall and event venue bookings with role-based access, approval logs, and an interactive schedule calendar—using flat text files for storage (no external database required).

## Features

- **Role-Based Authentication (`MainMenu1.java`):** Separate Admin and Student sign-up/login flows with SHA-256 hashing for new accounts and backward compatibility with existing `.txt` user records.
- **Main Workspace (`MainMenu2.java`):** Navy, gold, and cream RTU-themed interface with `CardLayout` navigation, hover states, and automatic view refreshes.
- **Two-Step Booking Form (`EventSchedulingFormPanel.java`):** Collects student information (with a `20xx-xxxxxx` ID placeholder and Contact omitted from the form), college/branch selection, sanitized inputs, and validated date/time ranges.
- **Request Logs & Approvals (`EventRequestTablePanel.java`):** Role-aware table for viewing submitted requests, updating statuses (`Pending`, `Approved`, `Declined`), and deleting entries with confirmation.
- **Interactive Calendar (`CalendarPanel.java`):** Monthly calendar view highlighting approved event dates in solid yellow/gold with hover tooltips showing event name, time, and venue.

## Project Structure

```text
.
├── MainMenu1.java               # Login and Sign Up window
├── MainMenu2.java               # Main dashboard and navigation
├── EventSchedulingFormPanel.java# Multi-step event booking form
├── EventRequestTablePanel.java  # Request table and admin approvals
├── CalendarPanel.java           # Monthly schedule calendar with tooltips
├── IMG/
│   └── Background.jpg           # Background artwork
├── admin_users.txt              # Admin credentials (local data)
├── student_users.txt            # Student credentials (local data)
├── requests.txt                 # Event booking records (local data)
└── README.txt                   # Legacy notes
