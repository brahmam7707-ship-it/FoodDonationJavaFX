# Food Donation JavaFX

## Project documentation

- [Academic project report with UI screenshots](docs/Food_Donation_NGO_Report_With_UI_Screenshots.docx)
- [HTML interface reference](docs/ai_studio_code.html)
- [Project presentation](docs/Food_Donation_NGO_Project_Presentation.pptx)

The screenshots in the report show the web prototype. The runnable application in this repository is the JavaFX desktop version described below.

A desktop food donation manager built with JavaFX and local text-file storage. No database is used. Records are saved under `data/` as Base64-encoded tab-separated rows so punctuation in user input remains safe.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- Internet access on the first build so Maven can download JavaFX dependencies

## Run

Open PowerShell in this folder and run the project launcher. It downloads Maven into the project-local `.tools` folder the first time; no system-wide Maven install is needed:

```powershell
.\mvnw.cmd clean javafx:run
```

Java 17 or newer must be installed and available as `java`.

The app includes dashboard counts, donor and NGO registration, donation management, matching, and persistence in `data/donors.txt`, `data/ngos.txt`, and `data/donations.txt`.
