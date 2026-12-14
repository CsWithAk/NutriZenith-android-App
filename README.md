# 🥗 NutriZenith — AI-Powered Personalized Nutrition App

<p align="center">
  <strong>Eat Smart. Live Healthy. Make Every Choice Count.</strong>
</p>

<p align="center">
  An intelligent Android application that explores personalized nutrition recommendations using Artificial Intelligence, Large Language Models, and Explainable AI.
</p>

<p align="center">
  <a href="https://github.com/CsWithAk/NutriZenith-android-App">
    <img src="https://img.shields.io/badge/Project-NutriZenith-2E8B57?style=for-the-badge&logo=android&logoColor=white" alt="NutriZenith"/>
  </a>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/AI-Google_Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Google Gemini"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM-orange?style=for-the-badge" alt="MVVM"/>
</p>

---

## 📌 About NutriZenith

**NutriZenith: Powered by Explainable AI** is an AI-driven nutrition project designed to explore how artificial intelligence can make personalized dietary guidance more accessible, understandable, and user-friendly.

The Android application integrates modern mobile development technologies with AI-powered assistance to support nutrition-related questions, dietary decision-making, and personalized recommendations.

By combining **Google Gemini, Kotlin, Jetpack Compose, Material 3, Room Database, SQLite, OkHttp, and MVVM architecture**, NutriZenith brings together intelligent assistance and native Android development in a single project.

The project emphasizes the potential of **Explainable AI (XAI)** to help users understand the reasoning behind AI-generated recommendations instead of simply receiving an answer without context.

### 🎯 Our Mission

To explore the use of AI in personalized nutrition by building an accessible, intelligent, and user-friendly mobile experience that encourages informed dietary choices.

## ✨ Key Features

### 🤖 1. AI-Powered Nutrition Assistant
- Supports nutrition-related questions through AI integration.
- Provides conversational assistance for dietary queries.
- Helps users explore food choices and healthy eating habits.

### 🥗 2. Personalized Nutrition Recommendations
- Designed to support personalized dietary guidance.
- Can incorporate relevant user information, preferences, and dietary requirements where implemented.
- Encourages more informed food and nutrition decisions.

### 🧠 3. Explainable AI Approach
- Focuses on making AI-generated guidance easier to understand.
- Encourages transparent explanations of recommendations.
- Supports the broader goal of improving user understanding and trust in AI-assisted nutrition.

### 👤 4. User Profile and Dietary Preferences
- Provides a foundation for maintaining relevant user information.
- Supports personalized experiences when profile and preference features are enabled.
- Can accommodate dietary preferences and restrictions according to the application's implementation.

### 📊 5. Nutrition and Wellness Tracking
- Provides opportunities for tracking dietary information and nutrition-related goals.
- Can support nutritional summaries and progress monitoring where available.
- Helps users explore a more structured approach to everyday eating habits.

### 📱 6. Modern Android User Interface
- Built with Kotlin and Jetpack Compose.
- Uses Material 3 design components.
- Designed for a clean, modern, and intuitive Android experience.

### 💾 7. Local Data Persistence
- Uses Room Database and SQLite for local data management.
- Supports structured storage of application data.
- Provides a foundation for efficient access to locally stored information.

### 🌐 8. API Integration
- Uses OkHttp for HTTP communication.
- Integrates with Google Gemini for AI-powered functionality.
- Can handle external service responses through the application's data layer.

*Note: Features such as BMI calculations, water-intake targets, meal planning, food diaries, PDF reports, and confidence scores should be documented as active features only when confirmed in the current source code.*

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary Android programming language |
| Android Studio | Development environment |
| Jetpack Compose | Modern declarative Android UI |
| Material 3 | UI components and design system |
| Google Gemini API | AI-powered nutrition assistance |
| Room Database | Structured local database access |
| SQLite | Local relational data storage |
| OkHttp | HTTP requests and API communication |
| MVVM | Separation of UI and application logic |
| Git & GitHub | Version control and collaboration |

## 🏗️ Application Architecture

NutriZenith uses the Model–View–ViewModel (MVVM) architectural pattern to support separation of concerns and maintainable application development.

```mermaid
flowchart TD
    A["User"] --> B["Jetpack Compose UI"]
    B --> C["ViewModel"]
    C --> D["Repository / Data Layer"]
    D --> E["Room Database"]
    E --> F["SQLite"]
    D --> G["OkHttp API Client"]
    G --> H["Google Gemini API"]
    H --> G
    G --> D
    D --> C
    C --> B
```

### Architecture Components

- **View:** Displays application screens through Jetpack Compose.
- **ViewModel:** Manages UI state and coordinates presentation logic.
- **Repository / Data Layer:** Organizes data access and communication with external services.
- **Room Database:** Provides an abstraction over local database operations.
- **SQLite:** Stores structured data locally.
- **OkHttp:** Facilitates HTTP communication with external APIs.
- **Google Gemini API:** Provides AI-generated responses for supported nutrition-related interactions.

The diagram illustrates the intended high-level architecture. The exact responsibilities and data flow should match the implementation in the repository.

---

## 🚀 Getting Started

Follow these steps to set up NutriZenith on your local machine.

# 🌿 NutriZenith – AI-Powered Nutrition & Wellness App

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android">
  <img src="https://img.shields.io/badge/Kotlin-Programming-purple?style=for-the-badge&logo=kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-UI-blue?style=for-the-badge">
</p>

<p align="center">
  **Your Smart Companion for Nutrition, Health & Wellness**
</p>

<p align="center">
  <a href="https://github.com/CsWithAk/NutriZenith-android-App/release/NutriZenith.apk">
    <img src="https://img.shields.io/badge/⬇%20Download%20APK-NutriZenith-brightgreen?style=for-the-badge">
  </a>
</p>

---

### Prerequisites

Make sure you have:

- [Android Studio](https://developer.android.com/studio)
- Android SDK configured in Android Studio
- A compatible JDK for the project's Gradle version
- Git installed on your system
- A Google Gemini API key, if required by the application

### Step 1: Clone the Repository

```bash
git clone https://github.com/CsWithAk/NutriZenith-android-App.git
```

Navigate to the project folder:

```bash
cd NutriZenith-android-App
```

### Step 2: Open in Android Studio

1. Launch Android Studio.
2. Select **Open**.
3. Choose the cloned `NutriZenith-android-App` directory.
4. Allow Gradle to synchronize the project.
5. Install any missing SDK components if prompted.

### Step 3: Configure the Gemini API

If the application requires a Gemini API key, obtain one through [Google AI Studio](https://aistudio.google.com/).

Configure the key using the configuration mechanism expected by your project. For example, if the Gradle build is designed to read a local Gradle property, you could use:

```properties
GEMINI_API_KEY=your_gemini_api_key
```

This example belongs in the appropriate local Gradle properties file only if the project explicitly supports that property. Update the variable name and configuration to match the source code.

**Security best practices:**

- Never commit API keys or credentials to GitHub.
- Keep local secrets out of version control.
- Add appropriate secret files to `.gitignore`.
- For production deployments, consider routing requests through a secure backend to protect API credentials.

### Step 4: Build and Run

1. Connect an Android device or start an emulator.
2. Select the application run configuration.
3. Click **Run ▶** in Android Studio.
4. Wait for the build to complete and the application to launch.

Alternatively, build a debug APK from the terminal.

**Windows:**

```powershell
.\gradlew.bat assembleDebug
```

**Linux / macOS:**

```bash
./gradlew assembleDebug
```

The debug APK is typically generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The output path may vary depending on the project configuration.

---

## 📂 Project Structure

The following is an illustrative Android project structure. Actual directory names may differ.

```text
NutriZenith-android-App/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── .../
│   │   │   │       ├── ui/
│   │   │   │       ├── viewmodel/
│   │   │   │       ├── data/
│   │   │   │       └── ...
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── ...
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

### Main Components

| Component | Responsibility |
|---|---|
| UI Layer | Screens and user interaction |
| ViewModel Layer | UI state and presentation logic |
| Data Layer | Data access and API integration |
| Local Database | Persistent local storage |
| AI Integration | Communication with the configured AI service |

---

## 🔬 Research and Innovation

NutriZenith explores the intersection of:

- Artificial Intelligence and Machine Learning
- Large Language Models (LLMs)
- Explainable Artificial Intelligence (XAI)
- Personalized Nutrition Recommendation Systems
- Android Application Development
- Human-centered AI experiences

The project investigates how AI-generated nutrition guidance can be presented in a way that is useful and understandable to users.

Potential research directions include:

1. Evaluating the quality and consistency of AI-generated nutrition recommendations.
2. Improving the clarity of explanations accompanying AI-generated responses.
3. Exploring personalization based on dietary preferences and relevant user context.
4. Investigating privacy-aware data storage and AI integration.
5. Evaluating the reliability and limitations of LLM-based nutrition assistance.

## 🧪 Testing and Quality Assurance

Before releasing an update, verify the following:

- [ ] The application builds successfully.
- [ ] The application launches on a supported Android device.
- [ ] UI components behave correctly.
- [ ] Local database operations work as expected.
- [ ] AI requests handle loading states and API errors.
- [ ] Network failures are handled gracefully.
- [ ] Sensitive credentials are not committed.
- [ ] Nutrition-related outputs include appropriate limitations.

Run the unit tests, instrumented tests, and lint tasks configured in the project.

---

## 🗺️ Future Enhancements

Potential improvements for future versions include:

- 🍎 Food and nutrient information lookup.
- 🥗 AI-assisted meal planning.
- 🎯 Personalized dietary goals.
- 📊 Nutrition dashboards and progress tracking.
- 💧 Water-intake tracking.
- 📈 Nutrition summaries and reports.
- 🌍 Multilingual nutrition assistance.
- 🔒 Enhanced privacy and data protection.
- 🧠 Further evaluation of AI explainability and recommendation quality.
- ♿ Improved accessibility and usability.

These items represent possible enhancements and are not necessarily available in the current version.

---

## ⚠️ Health and Safety Disclaimer

NutriZenith is an AI-assisted nutrition project intended for informational and educational purposes.

AI-generated content may contain inaccurate or incomplete information. The application should not replace professional medical advice, diagnosis, or treatment.

Users with medical conditions, allergies, specialized dietary requirements, or other health concerns should consult a qualified healthcare professional or registered dietitian before making significant dietary changes.

---

## 🤝 Contributing

Contributions, suggestions, bug reports, and improvements are welcome.

To contribute:

**1. Fork the repository**

Create your own copy of the project on GitHub.

**2. Create a feature branch**

```bash
git checkout -b feature/your-feature-name
```

**3. Make your changes and test them.**

**4. Commit your changes**

```bash
git add .
git commit -m "Add: describe your improvement"
```

**5. Push your branch**

```bash
git push origin feature/your-feature-name
```

**6. Open a Pull Request**

Describe your changes and explain how they improve the project.

Please follow good coding practices, keep contributions focused, and avoid committing sensitive information.

---

## 👨‍💻 About the Developer

**Mr. Amit Kumar**  
Computer Science and Engineering Student | Android Development | Artificial Intelligence | Data Science

Interested in building practical software solutions using AI, modern application development, and data-driven technologies.

<p>
  <a href="https://github.com/CsWithAk">
    <img src="https://img.shields.io/badge/GitHub-CsWithAk-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile"/>
  </a>
  <a href="https://www.linkedin.com/in/cswithak/">
    <img src="https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white" alt="LinkedIn Profile"/>
  </a>
</p>

**Project Repository:**  
[NutriZenith — Android App](https://github.com/CsWithAk/NutriZenith-android-App)

---

## 📄 License

                     Apache License
                Version 2.0, January 2004
              http://www.apache.org/licenses/

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

---

## 🙏 Acknowledgements

- Google for Android development tools and Gemini AI.
- The Kotlin and Android developer communities.
- Jetpack Compose and Material 3.
- Open-source developers and contributors who make modern software development possible.

---

<p align="center">
  <strong>🥗 NutriZenith — Smarter Nutrition Through AI.</strong>
</p>

<p align="center">
  Built with ❤️ by Mr. Amit Kumar.
</p>

<p align="center">
  ⭐ If you find this project interesting, consider starring the repository!
</p>
