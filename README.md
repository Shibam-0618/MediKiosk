# 🏥 MediKiosk
### Smart Digital Healthcare Assistance & Patient Management Platform

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-XML-blue?style=for-the-badge&logo=xml&logoColor=white" />
  <img src="https://img.shields.io/badge/Backend-Supabase-3FCF8E?style=for-the-badge&logo=supabase&logoColor=white" />
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" />
  <img src="https://img.shields.io/badge/Status-Active%20Development-blue?style=for-the-badge" />
</p>

<p align="center">
  <b>Digitizing Patient Intake. Organizing Medical Information. Simplifying Healthcare Workflows.</b>
</p>

---

## 📖 Overview

**MediKiosk** is an Android-based digital healthcare assistance platform designed to streamline patient onboarding, medical information collection, and doctor-facing workflows.

The application aims to reduce manual administrative work by providing a structured digital environment where patients can enter their information, manage medical history, and access organized healthcare workflows.

MediKiosk brings together patient identification, consent management, medical history, document scanning, health-related alerts, and doctor-facing functionality within a single Android application.

The project is being developed with a focus on accessibility, modular architecture, organized medical records, and future backend integration.

---

## 🎯 Problem Statement

Traditional healthcare workflows often involve manual patient registration, paper-based medical records, fragmented medical histories, and time-consuming information collection.

These challenges can make it difficult to organize patient information efficiently.

MediKiosk aims to address these workflow challenges through:

- Digital patient onboarding and identification.
- Structured medical information collection.
- Digital medical history management.
- Medical document scanning workflows.
- Health-related red-flag identification.
- Doctor-facing patient management interfaces.

---

## ✨ Key Features

### 👤 1. Patient Management

- Patient identification workflow.
- New patient registration.
- Patient information management.
- Digital consent management.
- Patient dashboard.

### 🩺 2. Medical Information Management

- Medical history interface.
- Medical information collection.
- Document scanning workflow.
- Medical summary interface.
- Red-flag identification interface.

### 👨‍⚕️ 3. Doctor Management System

- Doctor login interface.
- Demonstration doctor authentication.
- Individual doctor profiles.
- Doctor dashboard.
- Demonstration appointment queue.
- Patient search interface.
- Doctor recommendation interface.

### ☁️ 4. Backend & Database

- Supabase project configuration.
- Backend authentication integration.
- Foundation for cloud-based data management.
- Planned database-backed patient and appointment workflows.

---

## 🔄 Application Workflow

```mermaid
flowchart TD
    A([Launch MediKiosk]) --> B[Welcome Screen]
    B --> C[Language Selection]
    C --> D[Patient Identification]
    D --> E{Patient Type}
    E -->|New Patient| F[Patient Registration]
    E -->|Existing Patient| G[Patient Verification]
    F --> H[Consent Management]
    G --> H
    H --> I[Patient Home]
    I --> J[Medical History]
    J --> K[Document Scanning]
    K --> L[Medical Information]
    L --> M[Health Red-Flag Interface]
    M --> N[Medical Summary]
    N --> O([Patient Workflow])

    P([Doctor Portal]) --> Q[Doctor Login]
    Q --> R[Doctor Dashboard]
    R --> S[Demonstration Appointments]
    R --> T[Patient Search]
    R --> U[Doctor Recommendations]
```

*The diagram represents the application's intended module flow. Some connections and backend workflows remain under development.*

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Mobile Application | Android |
| Programming Language | Java |
| User Interface | XML |
| IDE | Android Studio |
| Backend Platform | Supabase |
| Authentication | Supabase Auth integration |
| Database | PostgreSQL via Supabase |
| Build System | Gradle |
| Version Control | Git & GitHub |

### Development Tools

- Android Studio
- Java Development Kit
- Android SDK
- Android Emulator
- Supabase Dashboard
- Git and GitHub

---

## 🏗️ Project Architecture

```text
MediKiosk/
│
├── app/
│   └── src/
│       └── main/
│           │
│           ├── java/com/Aarogya/medikiosk/
│           │   │
│           │   ├── MainActivity.java
│           │   ├── WelcomeActivity.java
│           │   ├── LanguageActivity.java
│           │   │
│           │   ├── PatientIdentificationActivity.java
│           │   ├── NewPatientActivity.java
│           │   ├── ConsentActivity.java
│           │   ├── PatientHomeActivity.java
│           │   │
│           │   ├── MedicalHistoryActivity.java
│           │   ├── DocumentScanActivity.java
│           │   ├── MedicalInformationActivity.java
│           │   ├── SummaryActivity.java
│           │   ├── RedFlagActivity.java
│           │   │
│           │   ├── DoctorLoginActivity.java
│           │   ├── DoctorDashboardActivity.java
│           │   ├── DoctorPatientSearchActivity.java
│           │   ├── DoctorRecommendationActivity.java
│           │   │
│           │   ├── Doctor.java
│           │   ├── DoctorRepository.java
│           │   ├── DoctorAuthManager.java
│           │   │
│           │   ├── PatientRepository.java
│           │   ├── PatientIdGenerator.java
│           │   ├── SupabaseAuthManager.java
│           │   └── SupabaseConfig.java
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   ├── mipmap/
│           │   ├── values/
│           │   └── xml/
│           │
│           ├── assets/
│           │   └── doctors.json
│           │
│           └── AndroidManifest.xml
│
├── supabase/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

Make sure you have:

- Android Studio installed.
- Compatible JDK and Android SDK.
- Android Emulator or physical Android device.
- Supabase account for backend configuration.

### 1. Clone the repository

```bash
git clone https://github.com/Shibam-0618/MediKiosk.git
```

### 2. Open the project

Open the cloned MediKiosk directory in Android Studio.

Allow Gradle to synchronize the project dependencies.

### 3. Configure Supabase

Configure your Supabase project URL and publishable key using the application's configuration.

Never expose service-role keys, secret keys, or database passwords in Android source code or GitHub.

### 4. Build the application

On macOS or Linux:

```bash
chmod +x gradlew
./gradlew assembleDebug
```

### 5. Run the application

Launch the application through Android Studio using an Android emulator or a connected Android device.

---

## 👨‍⚕️ Demonstration Doctor Accounts

The current doctor module supports local demonstration authentication.

| Doctor ID | Password |
|---|---|
| DOC001 | Demo@123 |
| DOC002 | Demo@123 |
| DOC003 | Demo@123 |

**Important:** These credentials are hardcoded for demonstration purposes. This authentication implementation is not production-ready and must be replaced before deployment.

The current dashboard displays fictional demonstration appointments rather than live appointment records.

---

## 📂 Major Application Modules

| Module | Activity |
|---|---|
| Welcome | WelcomeActivity |
| Language Selection | LanguageActivity |
| Patient Identification | PatientIdentificationActivity |
| Patient Registration | NewPatientActivity |
| Consent Management | ConsentActivity |
| Patient Home | PatientHomeActivity |
| Medical History | MedicalHistoryActivity |
| Document Scanning | DocumentScanActivity |
| Medical Information | MedicalInformationActivity |
| Red-Flag Interface | RedFlagActivity |
| Medical Summary | SummaryActivity |
| Doctor Login | DoctorLoginActivity |
| Doctor Dashboard | DoctorDashboardActivity |
| Doctor Patient Search | DoctorPatientSearchActivity |
| Doctor Recommendations | DoctorRecommendationActivity |

---

## 🔐 Security & Privacy

Healthcare applications require strong security and privacy protections.

MediKiosk is currently under active development and is not a production-ready clinical system.

Future security priorities include:

- Secure patient and doctor authentication.
- Role-based access control.
- PostgreSQL Row Level Security (RLS).
- Secure patient data storage.
- Protected medical document handling.
- Consent and access management.
- Audit logging.
- Secure session management.
- Security testing and privacy review.

**Do not use real patient records or sensitive medical information in the demonstration environment.**

MediKiosk is not a diagnostic or treatment system. Medical information and summaries must be reviewed by qualified healthcare professionals.

---

## 🗺️ Development Roadmap

- [x] Android project foundation.
- [x] Patient onboarding screens.
- [x] Patient identification workflow.
- [x] Consent management interface.
- [x] Medical history interface.
- [x] Document scanning interface.
- [x] Medical information interface.
- [x] Red-flag interface.
- [x] Medical summary interface.
- [x] Doctor demonstration login.
- [x] Doctor demonstration dashboard.
- [x] Doctor patient search and recommendation modules.
- [ ] Complete patient-to-doctor integration.
- [ ] Supabase-backed appointment management.
- [ ] Production-grade doctor authentication.
- [ ] Database-backed patient search.
- [ ] Role-based authorization and RLS policies.
- [ ] Secure medical document storage.
- [ ] End-to-end application testing.

---

## 🤝 Contributing

Contributions, suggestions, and ideas are welcome.

If you would like to contribute:

1. Fork this repository.
2. Create a feature branch.
3. Implement your changes.
4. Test your changes.
5. Submit a pull request.

---

## 👨‍💻 Developer

**Shibam Das**

B.Tech — Information Technology

Interested in cybersecurity, software development, cloud technologies, and building practical technology solutions.

<p align="left">
  <a href="https://github.com/Shibam-0618">
    <img src="https://img.shields.io/badge/GitHub-Shibam--0618-181717?style=for-the-badge&logo=github" />
  </a>
  <a href="https://www.shibamdas.com">
    <img src="https://img.shields.io/badge/Portfolio-Visit-00A98F?style=for-the-badge&logo=googlechrome&logoColor=white" />
  </a>
  <a href="https://linkedin.com/in/shibam-das-8262092a7">
    <img src="https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=for-the-badge&logo=linkedin" />
  </a>
</p>

---

<p align="center">
  <b>🏥 MediKiosk — Making Healthcare Workflows More Organized and Accessible.</b>
</p>

<p align="center">
  Built
.
