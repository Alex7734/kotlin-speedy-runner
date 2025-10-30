# Kotlin Speedy Runner

A desktop application for running Kotlin scripts built using Jetpack Compose Desktop. 

### 
Demo video:
<video src="https://github.com/user-attachments/assets/78b68abc-37eb-4653-bcff-c80321620be1" controls width="720"></video>

### Using Gradle Wrapper 

The project includes a Gradle wrapper (`gradlew`), so you don't need to install Gradle separately.

#### On macOS/Linux:
```bash
./gradlew build
```

#### On Windows:
```cmd
gradlew.bat build
```

## Running the Application

#### On macOS/Linux:
```bash
./gradlew run
```

#### On Windows:
```cmd
gradlew.bat run
```

## Usage

1. **Launch the application** using `./gradlew run`
3. **Edit & create your script** in the editor pane
4. **Save your script** using the save button (💾) or Ctrl+S (Cmd+S on macOS)
5. **Run your script** by clicking the "Run Script" button
6. **View output** in the output pane
7. **Provide input** if your script requires it (e.g., `readLine()`)


### Dependencies

Key dependencies are specified in `build.gradle.kts`:
- Kotlin 1.9.20
- Compose Desktop 1.5.11
- Material 3 Desktop 1.5.11
- Kotlin Scripting JSR-223 1.9.20

## Troubleshooting

### Java Version Issues

Ensure you have JDK 17 or higher:

```bash
java -version
```

You may need to set `JAVA_HOME` environment variable.

### Clan build directory

`./gradlew clean`

### Permission Issues (macOS/Linux)

If `gradlew` is not executable:

```bash
chmod +x gradlew
```
