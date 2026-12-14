# DroidDiff – Android APK Security Regression Detection

**A Static Analysis-Based Security Regression Detection Tool for Android Applications**

DroidDiff is an Android-based security analysis application that compares two versions of the same Android application (APK) to identify security changes, detect newly introduced vulnerabilities, and track previously fixed security issues.

It performs static analysis on APK files by examining Android manifests, extracting DEX strings, and applying security rules to identify potentially risky configurations and code-level indicators.

---

## 1. Project Overview

Android applications frequently receive updates to introduce new features, fix bugs, and improve functionality. However, these updates can unintentionally introduce security weaknesses or reintroduce previously fixed issues.

DroidDiff addresses this problem through **security regression analysis**.

It compares:
- **V1 – Baseline:** The original or reference APK.
- **V2 – Updated:** The modified APK.

The application analyzes both versions independently and compares their security findings to identify what has changed.

## 2. Key Features

- **APK Version Comparison:** Compare two versions of the same Android application.
- **Manifest Analysis:** Examine AndroidManifest.xml for security-sensitive configurations.
- **DEX String Extraction:** Extract strings from DEX files to identify potentially exposed sensitive information.
- **Security Rule Engine:** Apply static security rules to identify suspicious patterns.
- **Security Regression Detection:** Identify new, fixed, and unchanged security findings.
- **Severity Classification:** Categorize findings according to their severity, such as High, Medium, and Info.
- **Security Reports:** Generate a comparison report with categorized findings.
- **Scan History:** Access previously performed security scans.

## 3. How DroidDiff Works

The application follows a seven-stage analysis workflow.

1. **APK Selection:** The user selects the baseline APK (V1) and updated APK (V2).
2. **APK Metadata Extraction:** Extract application package information, version details, and DEX file information.
3. **Manifest Parsing:** Read and analyze the Android manifest of each APK.
4. **DEX String Extraction:** Extract strings from the application's DEX files.
5. **Security Rule Execution:** Run static security rules against both APK versions.
6. **Finding Comparison:** Compare security findings between V1 and V2.
7. **Report Generation:** Classify findings and display the final security comparison report.

### Finding Classification

| Classification | Meaning |
|---|---|
| NEW | Security finding introduced in V2 |
| FIXED | Finding detected in V1 but no longer detected in V2 |
| SAME / UNCHANGED | Finding detected in both versions |

## 4. Security Checks

DroidDiff provides security analysis across seven rule categories.

The application interface highlights categories including:

- **Permissions:** Identifies security-sensitive Android permissions.
- **Secrets:** Detects potential hardcoded credentials and API keys.
- **Cryptography:** Checks for potentially insecure cryptographic patterns.
- **Network:** Examines potentially risky network-related configurations.

Other checks include:

- Application debuggability.
- Sensitive information exposed in logs.
- Exported Android components, including activities and broadcast receivers.

### Example Security Findings

The demonstration security report includes findings such as:

| Security Finding | Severity |
|---|---|
| Potential Hardcoded Secret: AWS Access Key ID | High |
| Potential Hardcoded Secret: Google API Key | High |
| Potential Sensitive Information in Logs: PIN | High |
| Security-Sensitive Permission: CAMERA | High |
| Application Is Debuggable | High |
| Exported BroadcastReceiver | Medium |
| Exported Activity | Info |

These are static-analysis findings and should be validated against the actual application context.

## 5. Application Screenshots

### 5.1 Dashboard

The dashboard provides an overview of the application, security scan functionality, scan statistics, and recent scan history.

![DroidDiff Dashboard](docs/screenshots/01-dashboard.webp)
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/eebe757e-cf07-4bec-9263-d96e74359c5f" />


### 5.2 APK Version Selection

Users select two APK files belonging to the same application for security comparison.

![APK Version Selection](docs/screenshots/02-apk-selection.webp)


<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/0595e912-0b10-4da3-9889-3a32bcd44036" />
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/cb475ad4-b89f-4d9c-8a13-b689c49ef058" />


### 5.3 APK Metadata Extraction

After selecting the APK files, DroidDiff displays package name, version information, file size, and the number of DEX files detected.

![APK Metadata](docs/screenshots/03-apk-metadata.webp)
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/76756ff2-ce6f-4214-8817-40b55384ae16" />


### 5.4 Security Analysis Workflow

The application executes its analysis workflow, including manifest reading, DEX string extraction, security rule execution, and comparison of findings.

![Security Analysis](docs/screenshots/04-analysis.webp)
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/311a80aa-ad89-4baf-af7c-11f7d2f6ae4e" />


### 5.5 Security Comparison Report

The report provides an overview of newly introduced, fixed, and unchanged security findings.

![Security Report Summary](docs/screenshots/05-report-summary.webp)
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/253714be-c6cd-4b8d-876b-6cdb697a71a9" />


### 5.6 Fixed Security Findings

This section displays findings detected in the baseline APK that are no longer detected in the updated APK.

![Fixed Findings](docs/screenshots/06-fixed-findings.webp)

### 5.7 Persistent Security Findings

This section displays security findings that remain present across both APK versions.

![Persistent Findings](docs/screenshots/07-persistent-findings.webp)
<img width="720" height="1600" alt="image" src="https://github.com/user-attachments/assets/3ae9a3ff-05d8-4d76-bcd9-8db9484d99ca" />


## 6. Technologies Used

- **Programming Language:** Kotlin
- **Platform:** Android
- **UI Framework:** Jetpack Compose
- **Build System:** Gradle
- **Analysis:** Android Manifest Parsing and DEX String Extraction
- **Security Approach:** Static Application Security Analysis
- **Version Comparison:** Rule-based security finding comparison

## 7. Installation and Execution

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Android device or emulator

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/HARI24VEDHA/DroidDiff.git
   ```

2. Navigate to the project directory:

   ```bash
   cd DroidDiff
   ```

3. Open the project in Android Studio.

4. Allow Gradle to synchronize the project dependencies.

5. Connect an Android device or start an emulator.

6. Build and run the application.

Alternatively, build the debug APK using:

```bash
./gradlew assembleDebug
```

On Windows:

```bash
gradlew.bat assembleDebug
```

## 8. Example Analysis

In one demonstration scan, DroidDiff compared two versions of the DemoBank application.

**Package:** `com.hari.demobank`

| Result | Findings |
|---|---:|
| New | 0 |
| Fixed | 6 |
| Same / Unchanged | 6 |

The report also displays individual findings, their severity, and their classification.

*These values represent one demonstration scan, not guaranteed results for every APK comparison.*

## 9. Limitations

- DroidDiff performs static analysis and does not execute the target application.
- Detection depends on the implemented security rules and extracted APK information.
- Static findings may require manual verification to determine whether they represent exploitable vulnerabilities.
- Dynamic application behavior and runtime-only vulnerabilities are outside the scope of the current analysis.

## 10. Future Enhancements

- Expand security rule coverage.
- Improve detection accuracy and reduce false positives.
- Add deeper bytecode analysis.
- Integrate CVE and vulnerability intelligence sources.
- Generate downloadable PDF security reports.
- Introduce automated security testing pipelines.
- Add dynamic application security testing capabilities.

## 11. Author

**Harini V**

B.Tech – Computer Science and Engineering (Cyber Security)

- GitHub: https://github.com/HARI24VEDHA
- LinkedIn: https://linkedin.com/in/harini-v-670059288

---

**DroidDiff – Detecting Security Changes Before They Become Security Problems.**
