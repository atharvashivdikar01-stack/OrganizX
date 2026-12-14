OrganizX - Updated Working Project

REQUIREMENTS
1. JDK 8 or newer (JDK 23 is fine).
2. XAMPP with MySQL running.
3. The included lib/mysql-connector-java-8.0.26.jar.

DATABASE SETUP
1. Open http://localhost/phpmyadmin
2. Select the SQL tab and run:

CREATE DATABASE IF NOT EXISTS organizx_db;

3. In DBConnection.java, update USER and PASSWORD if your MySQL settings differ from root / blank password.
4. The application creates the users and organization_history tables automatically when it starts.

RUN ON WINDOWS (PowerShell)
1. Open PowerShell in this project folder.
2. Compile:
   javac -cp ".;lib\mysql-connector-java-8.0.26.jar" *.java
3. Run:
   java -cp ".;lib\mysql-connector-java-8.0.26.jar" Main

FIRST USE
1. Choose Register and create an account (username 3-30 characters; password at least 6 characters).
2. Choose Login and sign in.
3. Select a folder, then use the dashboard buttons.

FEATURE NOTES
- File organization processes files in the selected folder and its subfolders. It creates category folders inside each source folder. Existing category folders are not scanned again.
- Search scans subfolders and matches filenames by keyword.
- Duplicate Finder uses SHA-256 with buffered reading, so it does not load entire large files into memory. It reports duplicates; it does not delete them.
- Dashboard statistics count files recursively and refresh after selecting a folder and after organization.
- History is stored in MySQL per account. The history screen accepts an optional date in YYYY-MM-DD format.
- Registration stores salted PBKDF2 password hashes, not plain-text passwords.

IMPORTANT
Test the application first on a COPY of a sample folder. Organizing moves files into category folders. Do not test on important folders until you have confirmed the result.
