<img src="https://r2cdn.perplexity.ai/pplx-full-logo-primary-dark%402x.png" style="height:64px;margin-right:32px"/>

# QuizManager

A comprehensive JavaFX-based quiz management system designed for educational institutions. This project supports multiple user roles (Teacher and Student) and delivers a complete platform for creating, managing, and taking quizzes with real-time results and PDF report generation.

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
    - [Prerequisites](#prerequisites)
    - [Installation](#installation)
- [Project Structure](#project-structure)
- [Usage](#usage)
    - [Teacher Role](#teacher-role)
    - [Student Role](#student-role)
- [Data Storage](#data-storage)
- [Generating and Exporting Reports](#generating-and-exporting-reports)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [Future Enhancements](#future-enhancements)


## Project Overview

QuizManager is a desktop application built with JavaFX aimed at simplifying quiz management for educational settings. Teachers can create quizzes with multiple-choice questions, manage their availability, and analyze student performance through detailed reports. Students can easily take quizzes, track their progress, and receive instant feedback.

## Features

- Multi-role authentication (Teacher and Student)
- Quiz creation, editing, cancellation by Teachers
- Student quiz dashboard with categorized quiz statuses
- Interactive quiz taking with timer and answer navigation
- Auto and manual quiz submission
- Detailed result analysis with question-by-question breakdown
- Exportable PDF reports with university branding
- Filtering and searching quizzes by department, session, and status


## Technology Stack

- **Java 21+**: Backend and application logic
- **JavaFX 21**: User interface framework
- **Gson**: JSON serialization/deserialization
- **iText 7**: PDF report generation
- **File-based storage**: Using JSON and text files for persistent data


## Getting Started

### Prerequisites

- Java JDK 21 or newer installed
- JavaFX SDK 21 matching your JDK version
- Maven 3.6+ for dependency management
- An IDE like IntelliJ IDEA, Eclipse, or VS Code configured for JavaFX projects


### Installation

1. Clone or download the repository:

```
git clone https://github.com/yourusername/QuizManager.git
```

2. Open the project in your preferred IDE.
3. Add the JavaFX SDK library to your module path.
4. Build the project using Maven to resolve dependencies.
5. Run the application through the `QuizApp` class.

## Project Structure

```
src/main/java/com/example/quizmanager/
├── QuizApp.java                      # Main entry point
├── LoginController.java              # Manages login UI and logic
├── SignUpController.java             # Handles registration
├── TeacherDashboardController.java   # Teacher's dashboard and quiz management
├── StudentDashboardController.java   # Student's dashboard and quiz participation
├── CreateQuizController.java         # Quiz creation/editing interface
├── TakeQuizController.java           # Quiz participation interface
├── ResultsDialogController.java      # Displays quiz results and exports PDF
├── QuizDetailsDialogController.java  # Detailed quiz info view
├── Quiz.java                        # Quiz data model
├── Question.java                    # Question data model
├── QuizAttempt.java                 # Student attempt data model
├── LocalDateTimeAdapter.java        # Date-time JSON converter

src/main/resources/
├── hstu.png                        # University logo used in reports
├── login.fxml                      # Login UI layout
├── signup.fxml                     # Registration UI layout
├── teacher-dashboard.fxml          # Teacher dashboard UI
├── student-dashboard.fxml          # Student dashboard UI
├── create-quiz.fxml               # Quiz creation UI
├── take-quiz.fxml                 # Quiz participation UI
├── results-dialog.fxml            # Results dialog UI
├── quiz-details-dialog.fxml       # Quiz detail viewer UI
├── quiz-list-item.fxml            # Quiz list item template UI
└── student-quiz-list-item.fxml    # Student quiz item template UI

Data files (root directory):
- users.txt                       # User account info
- quizzes.json                   # Quiz definitions and metadata
- quiz_attempts.json             # Student quiz attempts
```


## Usage

### Teacher Role

- Login with teacher credentials.
- Create new quizzes with multiple-choice questions.
- Edit or cancel quizzes that are pending.
- View a list of quizzes by their current status.
- View detailed student participation and results.
- Export results as branded PDFs including university logo and print date.


### Student Role

- Login with student credentials.
- View available quizzes filtered by department and session.
- Take quizzes within the scheduled time frames.
- Navigate through questions, select answers, and submit.
- View detailed result analysis comparing student answers versus correct answers.
- Download personal result reports in PDF format.


## Data Storage

QuizManager uses JSON and text files to store data persistently:

- `users.txt`: Stores user information (email, name, role, etc.).
- `quizzes.json`: Contains quiz metadata and list of questions.
- `quiz_attempts.json`: Logs student answers mapped against unique question IDs.


## Generating and Exporting Reports

- Teachers can generate detailed reports via the "Results" view.
- Reports include student scores, counts of correct/wrong/unanswered questions.
- Exported PDFs include:
    - University logo (`hstu.png`)
    - University name and branding
    - Timestamp of report generation
- Uses the iText 7 library for PDF creation.


## Troubleshooting

- Ensure JavaFX SDK and dependencies are correctly configured in your IDE.
- JSON data files should have proper read/write permissions.
- Verify `hstu.png` exists in the resources folder for PDF branding.
- Confirm users.txt is correctly formatted for user authentication.
- For FXML loading errors, check that fx:controller attributes and file paths are correct.


## Contributing

Contributions to QuizManager are welcome! Please fork the repository, make your changes, and submit a pull request with detailed descriptions. Follow the project’s coding style and ensure code compiles with no errors.

## Future Enhancements

- Database integration (MySQL/PostgreSQL) for scalable data storage.
- Additional question types (true/false, essay).
- Enhanced security (password hashing, session management).
- Mobile and web app versions.
- Advanced analytics and trend reports.
- Multi-language and accessibility support.
