# CareerReady - Student Career Roadmap Planner

A Java Swing desktop application that helps university students track their career readiness, identify skill gaps, and plan their progression toward a target career.

Built for **BITP 3113 Object Oriented Programming**, Sem 2 2025/2026.

---

## What It Does

Most students don't know how job-ready they actually are until they're already applying. CareerReady gives a concrete answer. A student logs their skills, work experience, and certifications, picks a target career track, and the system calculates a weighted readiness score, shows exactly which skills are missing, and generates a step-by-step milestone roadmap. Everything updates live on the dashboard as the student adds more data.

---

## Features

**Career Readiness Score**
Calculates a score out of 100 using a weighted formula across four components.

```
Score = Skills (40%) + Experience (25%) + Certifications (20%) + CGPA (15%)
```

**Skill Gap Analyzer**
Splits missing skills into two categories - CRITICAL (required by the target career) and RECOMMENDED (nice-to-have). Shown directly on the dashboard.

**Career Path Recommender**
Scores the student against all available career tracks at once and ranks them. Tells the student which career they currently match best, and whether it differs from their target.

**Milestone Roadmap**
Generates a personalised progression plan. Each required skill becomes a milestone: Unlocked (proficiency ≥ 3), In Progress (proficiency 1–2), or Locked (not logged). Includes Industry Exposure and a final "Career Ready" milestone. Unlocked milestones earn achievement badges.

**Risk Indicator**
Colour-coded badge on the dashboard (Low / Medium / High) based on how many required skills are missing.

**Analytics Charts**
Four JFreeChart visualisations: readiness score breakdown, score trend over time, skill proficiency distribution, and milestone completion.

**PDF Report Export**
Generates an 8-section PDF report via OpenPDF - student profile, target career, match score, skill analysis, experience, certifications, roadmap, and recommendations.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| GUI | Java Swing (multi-window JFrame) |
| Architecture | MVC (model / api / util / db / view) |
| Database | MySQL 8.x |
| Charts | JFreeChart |
| PDF export | OpenPDF (`org.openpdf`) |
| DB connector | MySQL Connector/J |

---

## Prerequisites

Before running the project, make sure to have:

- **JDK 17 or higher** installed
- **XAMPP** (or any MySQL server) running on `localhost:3306`
- The following JAR files added to the project classpath:
  - `jfreechart-*.jar`
  - `openpdf-*.jar`
  - `mysql-connector-j-*.jar`

---

## Database Setup

1. Start MySQL server (e.g. via XAMPP).
2. Open MySQL Workbench or phpMyAdmin.
3. Run the schema file to create the database and seed the career profiles:

```
database/careerready_schema.sql
```

This creates the `careerready_db` database with six tables: `users`, `skills`, `certifications`, `experiences`, `career_profiles`, and `readiness_history`. It also inserts the six career track profiles.

The default connection uses:
- Host: `localhost:3306`
- Database: `careerready_db`
- Username: `root`
- Password: *(empty)*

If  MySQL setup uses a different password, update `DBConnection.java` in the `db` package before running.

---

## How to Run

1. Clone the repository.

```bash
git clone https://github.com/zaiki505/careerready.git
```

2. Open the project in an IDE (Eclipse recommended).
3. Add the three JAR files to the project's build path / classpath.
4. Make sure the MySQL server is running and the schema has been applied.
5. Run `view/Main.java` as the entry point.

The login screen will open. Register a new account to get started.

---

## Project Structure

```
src/
├── db/
│   └── DBConnection.java           MySQL connection + error tracking
│
├── model/
│   ├── UserOwnedEntity.java        Abstract base class (inheritance root)
│   ├── User.java
│   ├── Skill.java
│   ├── Certification.java
│   ├── Experience.java
│   ├── CareerProfile.java
│   └── CareerMilestone.java        Immutable - all fields final
│
├── api/
│   ├── UserAPI.java                Register, login, update profile
│   ├── SkillAPI.java               CRUD + search + soft delete
│   ├── CertificationAPI.java       CRUD + search + soft delete
│   ├── ExperienceAPI.java          CRUD + search + soft delete
│   └── CareerProfileAPI.java       Load profiles, log readiness history
│
├── util/
│   ├── ReadinessCalculator.java    Weighted score formula (calculation module)
│   ├── CareerAnalyzer.java         Skill gaps, risk, recommender, insights
│   ├── CareerProgressionEngine.java  Milestone roadmap builder
│   ├── ChartGenerator.java         JFreeChart factories
│   ├── PDFGenerator.java           OpenPDF report generator
│   └── Courses.java                Static course name list
│
└── view/
    ├── Main.java                   Entry point
    ├── UI.java                     Shared styling (palette, fonts, buttons)
    ├── LoginForm.java
    ├── RegisterForm.java
    ├── DashboardForm.java          Hub window
    ├── ProfileForm.java
    ├── SkillForm.java
    ├── ExperienceForm.java
    ├── CertificationForm.java
    ├── RoadmapForm.java
    └── ReportForm.java

database/
└── careerready_schema.sql 
```

---

## Supported Career Tracks

The system ships with six built-in career profiles:

| Career Track | Example Required Skills |
|---|---|
| Software Developer | Java, Python, Git, SQL |
| Network Engineer | Linux, Networking fundamentals |
| Database Administrator | MySQL, SQL |
| Interactive Media Developer | HTML, CSS, JavaScript |
| Game Developer | C++, C# |
| Cloud Engineer | Linux, Python, SQL |

Recommended (nice-to-have) skills are also mapped per track inside `CareerAnalyzer.java`.

---

## OOP Concepts Applied

| Concept | Where |
|---|---|
| **Abstraction** | `UserOwnedEntity` - abstract class with abstract `getSummary()` |
| **Inheritance** | `Skill`, `Certification`, `Experience` all extend `UserOwnedEntity` |
| **Polymorphism** | `getSummary()` called generically in the PDF report across different entity types |
| **Encapsulation** | Private fields + getters/setters in all model classes |
| **Immutability** | `CareerMilestone` - all fields `final` |
| **Static utility pattern** | `ReadinessCalculator`, `CareerAnalyzer`, `CareerProgressionEngine`, `UI` |
| **GUI inheritance** | Every form `extends JFrame`; custom button overrides `paintComponent` |
| **Event handling** | `ActionListener`, `WindowAdapter`, `MouseAdapter` throughout the view layer |
| **Generics** | `UI.field(T extends JComponent)`, `JComboBox<String>`, `Map<String, Double>` |

---

## Course Info

**Course:** BITP 3113 - Object Oriented Programming
**Semester:** 2, 2025/2026
**Institution:** *Universiti Teknikal Malaysia Melaka*
