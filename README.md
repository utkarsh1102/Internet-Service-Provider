# ISP Customer Management System

A robust, full-stack Spring Boot application designed to manage Internet Service Provider (ISP) customer operations and administrative tasks. This system provides a secure, web-based interface for administrators to register, manage, and track customer data in real-time.

## 🚀 Features

* **Admin Dashboard:** Secure, centralized portal for administrative staff to oversee operations.
* **Customer Management:** Streamlined workflow for adding and updating customer profiles. Includes frontend validations to prevent double-submissions and data duplication.
* **Database Integration:** Fully integrated with a remote MySQL database using Hibernate/JPA for efficient data persistence.
* **Email Notifications:** Built-in SMTP configuration for automated email dispatch.
* **Secure Configuration:** Adheres to 12-Factor App principles by strictly utilizing environment variables for sensitive credentials, ensuring no secrets are committed to the source code.

## 🛠️ Tech Stack

* **Backend:** Java 17, Spring Boot 3.x, Spring Data JPA, Spring Security (Basic)
* **Database:** MySQL
* **Frontend:** HTML5, CSS3, Vanilla JavaScript
* **Build Tool:** Maven
* **Deployment:** Ubuntu Linux VPS, Executable `.jar`

## 📋 Prerequisites

To run this project locally, you will need:
* Java Development Kit (JDK) 17 or higher
* Maven 3.6+
* A running instance of MySQL (Local or Remote)

## 🔐 Configuration & Environment Variables

For security reasons, this application **does not** hardcode database passwords or email credentials in the `application.properties` file. 

Before running the application, you must configure the following environment variables on your local machine or IDE:

* `DB_PASSWORD`: The password for your MySQL database.
* `EMAIL_PASSWORD`: The app password for your SMTP mail server.
* `USER_PASSWORD`: The secure password for the Admin dashboard login.

*(Note: If you are using IntelliJ IDEA, you can add these by going to `Edit Configurations...` -> `Environment variables` and separating them with semicolons).*

## 💻 Local Development Setup

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/utkarsh1102/mySpringApp.git](https://github.com/utkarsh1102/mySpringApp.git)
   cd mySpringApp
Set up the Database:
Ensure your MySQL server is running. The application is configured to auto-generate the necessary tables (spring.jpa.hibernate.ddl-auto=update), so you only need to ensure the target database exists.

Run the Application:
If your environment variables are set in your terminal, you can start the application using Maven:

Bash
mvn spring-boot:run
Alternatively, run the InternetServiceProviderApplication.java main class directly from your IDE.

Access the Application:
Open your browser and navigate to: http://localhost:8080

📦 Deployment (Production)
This application is designed to be deployed as a standalone executable JAR file on a Linux VPS.

Build the production JAR:

Bash
mvn clean package
This will generate a .jar file in the /target directory.

Run on the Server:
Transfer the JAR to your server. When executing the application, pass the environment variables securely inline or via a systemd service file:

Bash
DB_PASSWORD="your_db_password" EMAIL_PASSWORD="your_email_password" java -jar target/isp-app.jar
🤝 Contributing
When contributing to this repository, please ensure that no sensitive data (passwords, production IP addresses, or API keys) is ever pushed to version control. Always utilize the ${VARIABLE_NAME} syntax in configuration files.
