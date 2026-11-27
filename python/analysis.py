"""
Optional Python analysis module for Gym Membership Management System.
Install: pip install pandas matplotlib seaborn mysql-connector-python
Update the MySQL password before running.
"""
import mysql.connector
import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns

conn = mysql.connector.connect(
    host="localhost",
    user="root",
    password="Gym@2026$",
    database="gym_management"
)

attendance = pd.read_sql("""
    SELECT attendance_date, member_id
    FROM attendance
""", conn)

memberships = pd.read_sql("""
    SELECT p.plan_name, COUNT(*) AS member_count
    FROM membership m
    JOIN plan p ON m.plan_id = p.plan_id
    GROUP BY p.plan_name
""", conn)

workload = pd.read_sql("""
    SELECT t.trainer_name, COUNT(a.member_id) AS assigned_members
    FROM trainer t
    LEFT JOIN trainer_assignment a ON t.trainer_id = a.trainer_id
    GROUP BY t.trainer_id, t.trainer_name
""", conn)

# Preprocess attendance data
if not attendance.empty:
    attendance["attendance_date"] = pd.to_datetime(attendance["attendance_date"])
    attendance = attendance.dropna(subset=["attendance_date", "member_id"])
    daily = attendance.groupby("attendance_date")["member_id"].nunique()

    daily.plot(kind="bar", title="Daily Gym Attendance")
    plt.xlabel("Date")
    plt.ylabel("Unique Members")
    plt.tight_layout()
    plt.savefig("../diagrams/daily_attendance.png")
    plt.show()

if not memberships.empty:
    memberships = memberships.fillna({"member_count": 0})
    plt.figure()
    plt.pie(memberships["member_count"], labels=memberships["plan_name"], autopct="%1.1f%%")
    plt.title("Membership Plan Popularity")
    plt.tight_layout()
    plt.savefig("../diagrams/membership_popularity.png")
    plt.show()

if not workload.empty:
    workload["assigned_members"] = workload["assigned_members"].fillna(0)
    sns.barplot(data=workload, x="trainer_name", y="assigned_members")
    plt.title("Trainer Workload")
    plt.xlabel("Trainer")
    plt.ylabel("Assigned Members")
    plt.xticks(rotation=20)
    plt.tight_layout()
    plt.savefig("../diagrams/trainer_workload.png")
    plt.show()

conn.close()
