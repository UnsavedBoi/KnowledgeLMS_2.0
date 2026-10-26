# KnowledgeLMS 2.0 — Build & Run Instructions

## Prerequisites
- JDK 26 at `C:\Program Files\Java\jdk-26.0.2.1`
- MySQL running on localhost:3306
- Database: KnowledgeLMS_2.0 (created via Library_Management_System.sql)

## Option 1: Double-click launcher
Double-click `Launch_knowledgelms.bat`

## Option 2: Run from command prompt
```cmd
cd "C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\KnowledgeLMS_2.0_Java_Project\KnowledgeLMS"
"C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe" ^
  --module-path "C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\javafx-sdk-26\lib" ^
  --add-modules javafx.controls,javafx.fxml,javafx.graphics ^
  -cp "KnowledgeLMS-2.0.jar;C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\mysql-connector-j-26.7.0\mysql-connector-j-26.7.0\mysql-connector-j-26.7.0.jar" ^
  knowledgelms.MainApp
```

## Option 3: From IntelliJ IDEA
1. Run → Edit Configurations
2. Set Main class to: `knowledgelms.MainApp`
3. VM options:
   ```
   --module-path "C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\javafx-sdk-26\lib" --add-modules javafx.controls,javafx.fxml
   ```
4. Run!
