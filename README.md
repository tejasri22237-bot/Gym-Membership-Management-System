# Gym Membership Management and Fitness Activity Analysis System

## Technologies
- Java 17+
- MySQL 8+
- JDBC (MySQL Connector/J)
- Python 3
- Pandas, Matplotlib, Seaborn, mysql-connector-python

## Database setup
1. Open MySQL Workbench or MySQL command line.
2. Run `database/gym.sql`.
3. Edit DB_URL, DB_USER and DB_PASSWORD in `src/GymManagementApp.java`.

## Run Java application
1. Add MySQL Connector/J JAR to your project classpath.
2. Compile: `javac -cp .:mysql-connector-j-<version>.jar src/GymManagementApp.java`
3. Run (Linux/macOS): `java -cp src:mysql-connector-j-<version>.jar GymManagementApp`
4. On Windows, replace `:` with `;` in the classpath.

The sample source uses Java 17 text blocks and switch expressions.

## Run Python analysis
1. Install dependencies: `pip install pandas matplotlib seaborn mysql-connector-python`
2. Update the database password in `python/analysis.py`.
3. Run from the `python` folder: `python analysis.py`.

## Main features
Member registration, plan management, membership registration, attendance, trainer management,
trainer assignment, membership status and summary reporting.

## Notes
This is an educational prototype. Configure credentials locally and do not commit real passwords
to a public repository. Python charts require sample records in the database.
