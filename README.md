# OutageBoard

An Android app for reporting water, power and WiFi outages in hostels and on campus.

## Features
- Report an outage by type and place
- Live list of reports with the time posted
- "Me too" button, counted once per phone
- Mark your own report as resolved
- Active/Resolved tabs and a filter by place

## Built with
Kotlin, Jetpack Compose, Firebase Authentication (anonymous) and Cloud Firestore

## Setup
1. Create a Firebase project and add an Android app with the package `com.sandra.outageboard`.
2. Put your `google-services.json` in the `app` folder.
3. Enable Anonymous sign-in and create a Firestore database.
4. Add Firestore security rules for the `reports` collection.
5. Run from Android Studio.
