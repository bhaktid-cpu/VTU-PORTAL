# VTU Student Academic Portal — Java edition
Micro-project for 1BCS302, 2025 scheme. Educational prototype, not an official VTU service.

## Run locally (JDK 17+)
Open CMD in this folder:
```
javac -d out -sourcepath src src/portal/Main.java
java -cp out portal.Main
```
Visit http://localhost:8080. Register a test account. Records are saved in data/students.bin; sessions reset on restart. Do not upload the data directory to GitHub.

## Render deployment
Upload this folder to GitHub. Create a Web Service with Docker runtime. Root Directory is the folder containing Dockerfile (empty if at repository root). Dockerfile path ./Dockerfile, build context ., Docker Command empty. Set SECURE_COOKIE=true for HTTPS. PORT is read automatically. Local file storage on free hosting can disappear on redeploy/restart; persistent disk and DATA_FILE pointing into it are needed for durable hosted records. Vercel does not run this persistent Java server directly.

## Features and syllabus mapping
- Module 1: primitives, operators, loops, switch, arrays (ReportGenerator[]), conditionals.
- Module 2: Student/Subject constructors, this, encapsulation (Subject marks, Person name), static/final, overloaded calculate methods in AcademicResult.
- Module 3: Person -> Student inheritance, super, abstract classes, ResultCalculator interface/default/static methods, overridden calculate and role, dynamic dispatch via ResultCalculator in ReportGenerator, packages.
- Module 4: InvalidMarksException, throw/throws, try/catch/finally, multiple catch, ReportGenerator extends Thread, start/join. Eight semester workers calculate independent results; educational demonstration, not a speed claim.
- Module 5: Grade, Branch and Status enums, values/valueOf, Integer.valueOf, autoboxing keys in Repository<Integer,Subject>, generic Repository<K,V>.

Java handles authentication, validation, persistence, grade calculation, SGPA/CGPA, backlog changes and report generation. HTML/CSS/JS handle presentation and cursor effects only. No Supabase or Node required. Browser Print / Save as PDF replaces the original PDF library. SGPA uses saved subjects. Backlogs are manually tracked, separate from failed-subject count. Grading thresholds and percentage conversion are retained from the original project's assumptions; confirm scheme-specific rules with instructor. This is a rebuilt interface, not a pixel-identical React port. No email verification, password reset, production security review or official VTU integration. Use fictional student details for demonstrations.
