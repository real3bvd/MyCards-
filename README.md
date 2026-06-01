# Flashcard Study Hub

Flashcard Study Hub is a JavaFX desktop app for studying with custom question-and-answer flashcards.

## Features

- User registration, login, and logout
- Passwords stored with salted PBKDF2 hashes
- Add, update, and delete flashcards
- Study mode with hidden answers
- Previous, next, and shuffle controls
- Local file processing with automatic save/load
- Separate flashcard collections for each user account

## Technologies

- Java
- JavaFX
- Maven

## Run

Install Java 17+, then run this on Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

If Maven is already installed globally, this also works:

```powershell
mvn clean javafx:run
```

The app stores data locally in:

```text
%USERPROFILE%\.flashcard-study-hub\data.properties
```

## Project Structure

```text
src/main/java/com/mycards/flashcards
  FlashcardApp.java
  ui
    AuthView.java
    MainView.java
    UiStyles.java
  model
    AppData.java
    Flashcard.java
    UserAccount.java
  persistence
    DataStore.java
    PasswordService.java
docs
  detailed-Report.pdf
  2page-summary.pdf
  screenshots
pom.xml
mvnw
mvnw.cmd
.mvn/wrapper
  maven-wrapper.jar
  maven-wrapper.properties
```
