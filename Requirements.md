
Untitled0.ipynb_
[ ]


Start coding or generate with AI.

AirportLuggageManagement – Final Project (Capstone)
Airport Luggage Management System
Final Integrated Solution – GUI, Simulation, Storage, Logging, Concurrency
🎓 Topic: Fully Integrated Airport Luggage Management System with GUI, Simulation, Logging, Concurrency & Exception Handling

This final capstone builds upon Assignments 1–3 and completes the project by adding a full JavaFX graphical interface, simulation controls, improved exception handling, and unit tests for all submodules.
👥 Team Members and Final Roles
Team Member 	Final Role / Responsibility 	Key Files
Mohammed 	Workflow & File Operations Integration Lead – integrated storage, logs, file metadata, and task workflow into the GUI 	AirportLuggageApp.java (options 1–3), MainIntegrationTest.java
Junaid 	Simulation & Concurrency Logic Lead – refined charging simulation, improved scheduling, integrated parallel task runner into GUI 	ChargingSim.java, ConcurrentTasksRunner.java, AirportLuggageApp.java (option 6 section), Simulation unit tests
Ali Murad 	GUI & System Integration Lead – built the entire JavaFX control dashboard, connected all modules, added delete/archive features, and GUI testing 	AirportLuggageApp.java, LoggerTest.java, LogMetaTest.java, AirportLuggageAppTest.java
🏗️ Final Project Structure:

FinalProject/ ├─ src/com/bangs/luggage/

│ ├─ ChargingSim.java

│ ├─ ConcurrentTasksRunner.java

│ ├─ AirportLuggageApp.java

│ ├─ Logger.java

│ ├─ LogMeta.java

│ ├─ Task.java

│ ├─ TaskManager.java

│ ├─ StorageManager.java

│ └─ Equipment.java

│

└─ test/com/bangs/luggage/

├─ ChargingSimTest.java

├─ ConcurrentTasksRunnerTest.java

├─ LoggerTest.java

├─ LogMetaTest.java

├─ AirportLuggageAppTest.java

├─ MainIntegrationTest.java

└─ JUnit tests
1️⃣ New JavaFX GUI – AirportLuggageApp.java

The system is now fully graphical:

    Left menu for all operations (1–6)
    Top simulation panel (N/K/M)
    Center output console
    File operations integrated (create, delete, move, archive)
    Simulation integrated (charging + parallel tasks)
    Error handling via alerts
    Logging displayed in GUI

2️⃣ Simulation and Concurrency Upgrades

    Station-based sorting
    Start/end schedule format
    Arrival-driven waiting computation
    GUI-friendly output formatting
    Non-blocking background threads

3️⃣ Exception Handling

Every GUI action is wrapped in:

java

try { // operation } catch (Exception ex) { showError("Operation failed", ex); }

Backend exceptions are logged and surfaced safely.
4️⃣ Final Unit Tests

GUI startup test

Simulation tests

Concurrency tests

Logging and metadata tests

Full integration test

🧪 Tools Used

Language: Java SE 23, Java JDK 25

IDE: Eclipse

Framework: JavaFX 21+

Testing: JUnit 5

Exception Handling: Custom classes from HA2

Build: Standard JDK
Colab paid products - Cancel contracts here
