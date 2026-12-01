# Student Task Management System - Backend

Developed by Code Titans Team.

## Technologies
- Java 21
- Java Servlets
- Apache Tomcat 9
- Microsoft SQL Server
- JDBC
- Maven
- Gson
- BCrypt

## Features
- User Registration and Login
- Password Hashing
- Session Management
- Task CRUD Operations
- User Data Isolation

## Setup
1. Configure SQL Server.
2. Create StudentTaskManagementDB.
3. Configure the student_task_api database user.
4. Set the DB_PASSWORD environment variable.
5. Build using mvn clean package.
6. Deploy StudentTaskAPI.war to Tomcat 9.

## API Endpoints
- POST /StudentTaskAPI/api/auth
- POST /StudentTaskAPI/api/tasks

## Testing
Authentication, CRUD and user isolation tested locally.
