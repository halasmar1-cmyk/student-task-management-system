\# Student Task Management System - API Documentation



Team: Code Titans



\## Base URL



Local computer:

http://localhost:8080/StudentTaskAPI



Android Emulator:

http://10.0.2.2:8080/StudentTaskAPI



\## Request Format



Method: POST

Content-Type: application/x-www-form-urlencoded

Response Format: JSON



\## 1. Authentication API



Responsible Android Developer: Ali



Endpoint: /api/auth



\### Register



Parameters:

\- action=register

\- name

\- email

\- password



Success Response:

{"status":"success","message":"Registered"}



\### Login



Parameters:

\- action=login

\- email

\- password



Success Response Example:

{"status":"success","userId":4,"name":"TestUser"}



The Android application must save and send

the JSESSIONID cookie after successful login.



\## 2. Task Management API



Responsible Android Developer: Momen



Endpoint: /api/tasks



All task requests require a valid session cookie.



\### Create Task



Parameters:

\- action=create

\- title

\- description

\- dueDate

\- priority



\### List Tasks



Parameters:

\- action=list



\### Update Task



Parameters:

\- action=update

\- taskId

\- title

\- description

\- dueDate

\- priority

\- status



\### Delete Task



Parameters:

\- action=delete

\- taskId



\## 3. Accepted Values



Priority:

\- Low

\- Medium

\- High



Status:

\- Pending

\- In Progress

\- Completed



Date Format:

yyyy-MM-dd



\## 4. Security



\- Passwords are hashed using BCrypt.

\- Database queries use PreparedStatement.

\- Authentication uses server-side sessions.

\- Users can only access their own tasks.

\- Database passwords are stored in environment variables.



\## 5. Testing Results



\- Registration: Passed

\- Login: Passed

\- Create Task: Passed

\- List Tasks: Passed

\- Update Task: Passed

\- Delete Task: Passed

\- Unauthorized Access: Blocked

\- User Data Isolation: Passed



\## 6. Development Notes



\- Tomcat and SQL Server must be running.

\- Local HTTP is for development only.

\- Production deployment requires HTTPS.

\- Android integration testing is pending.

