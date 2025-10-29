# Calm Color Palette - Android Project

## Project Overview

The **Calm Color Palette** is a comprehensive Android application designed to promote user well-being by facilitating mood tracking, visualization, and digital report generation. The application provides tools for users to log their daily emotional state and generate a secure PDF summary of their weekly mood distribution.

This project demonstrates core Android development concepts, including data persistence, UI/UX design, and inter-app communication.

## Key Features

* **Mood Logging:** Simple interface to log daily emotional entries.
* **Weekly Visualization:** Data is presented via a clear, concise pie chart to visualize mood distribution over the last 7 days.
* **PDF Report Generation:** Dynamically creates a localized PDF report detailing weekly mood data.
* **Secure Sharing:** Implements **Android FileProvider** setup to securely share the generated PDF report via email, resolving common `File Provider Error` issues.
* **Localization Support:** Basic support for localized strings.

## Technical Implementation Highlights

* **Architecture:** Utilizes Room Persistence Library for local data management.
* **Sharing Mechanism:** Correct implementation of **Content URI** using `FileProvider` as required by modern Android security standards.
* **Core Languages:** Kotlin and Java.

## Developer

* **Name:** [Jinesh Jain]
* **Course:** [MCA]

---
