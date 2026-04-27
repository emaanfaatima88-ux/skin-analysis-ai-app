# SkinBuddy 🌿
### AI-Powered Skincare Assistant for Android

SkinBuddy is a free Android application that helps users identify common skin conditions and discover natural remedies — all in one place. Unlike other skincare apps that restrict image analysis behind a paywall, SkinBuddy is completely free with no subscription required.

---

## The Problem It Solves

Many people experience common skin issues but lack access to reliable, personalized skincare guidance. They either rely on unverified online sources or cannot afford dermatology consultations. SkinBuddy bridges this gap by combining on-device AI detection with intelligent remedy search — giving users a unified, trustworthy, and free platform for basic skin health guidance.

---

## Screenshots

| Splash Screen | Onboarding | Home & Remedy Search |
|---|---|---|
| ![Splash](screenshots/splash.png) | ![Onboarding](screenshots/onboarding.png) | ![Home](screenshots/home.png) |

| Skin Type Selection | AI Detection & Chatbot |
|---|---|
| ![Skin Types](screenshots/skin_types.png) | ![Chatbot](screenshots/chatbot.png) |

---

## Features

### Core Features
- User registration and login via Firebase Authentication
- Image upload from gallery for skin analysis
- On-device skin issue detection using MobileNet (no internet required for detection)
- Displays detected skin condition with confidence result

### AI Features
- AI chatbot powered by Gemini API — ask any skincare question after image analysis
- Smart remedy search powered by Groq API
  - Search by skin issue (e.g., "acne", "dry skin")
  - Search by available ingredients (e.g., "aloe vera", "honey")

### Remedy Features
- Browse predefined natural remedies by skin type
- Save remedies to personal Favorites
- Remove remedies from Favorites

### System Highlights
- Fully dynamic AI-generated responses — not static or pre-written
- Completely free — no subscription, no image analysis limits
- Firebase Firestore for storing user favorites securely

---

## Tech Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| IDE | Android Studio |
| ML Model | MobileNetV3Large (pretrained CNN) |
| AI Chatbot | Gemini API |
| Remedy Search | Groq API |
| Authentication | Firebase Authentication |
| Database | Firebase Firestore |

---

## Architecture

The app follows a standard Android MVVM-inspired structure:

- **ML Layer** — MobileNetV3Large runs on-device for skin detection (no API call needed)
- **AI Layer** — Gemini API handles conversational chatbot interaction post-detection
- **Search Layer** — Groq API generates dynamic remedy results based on user queries
- **Data Layer** — Firebase Firestore persists user favorites across sessions

---

## Getting Started

### Prerequisites
- Android Studio (latest version)
- Android device or emulator running API 24+
- Gemini API key (get one free at [aistudio.google.com](https://aistudio.google.com))
- Groq API key (get one free at [console.groq.com](https://console.groq.com))
- Firebase project with Authentication and Firestore enabled

### Setup
1. Clone the repository
```bash
git clone https://github.com/emaanfaatima88-ux/skin-analysis-ai-app.git
```
2. Open the project in Android Studio
3. Add your API keys in `SkinTypeSelection.kt` and the relevant files
4. Connect your Firebase project by adding your `google-services.json` to the `app/` folder
5. Build and run on your device

---

## What I Learned Building This

- Deploying a pretrained CNN model (MobileNetV3) on Android for real-time inference
- Integrating multiple AI APIs (Gemini + Groq) into a single coherent user experience
- Managing Firebase Authentication and Firestore in a production-style Android app
- Designing a multi-screen Android app with consistent UI/UX using Kotlin

---

## About the Developers

This project was collaboratively built as a Final Year Project by:

**Emaan Fatima** — Final year Software Engineering student passionate about building AI-powered Android applications.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue)](https://linkedin.com/in/YOUR-LINKEDIN-HERE)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black)](https://github.com/emaanfaatima88-ux)

**Zarfishan Tehseen** — Final year Software Engineering student and co-developer of SkinBuddy.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue)](https://linkedin.com/in/ZARFISHAN-LINKEDIN-HERE)

---

> ⚠️ API keys have been removed from this repository for security. You will need to add your own keys to run the project locally.
