# PicPulse 📸✨

**PicPulse** is a modern, feature-rich Android social media application built from scratch using **Kotlin** and **Jetpack Compose**. It delivers a high-performance, Instagram-style user experience complete with real-time post synchronization, secure authentication, cloud image hosting, and an immersive dark purple UI design.

---

## 🌟 Key Features

* **🔐 Secure Authentication:** Complete user lifecycle management (Signup, Login, Logout) powered by **Firebase Authentication** with automatic persistent sessions.
* **⚡ Real-Time Feed & Database:** Dynamic post streaming and instantaneous like updates via **Firebase Firestore** real-time snapshot listeners (`addSnapshotListener`).
* **☁️ Cloud Image Storage:** Seamless multi-part image uploads from the phone's gallery directly to **Cloudinary**, generating secure public URLs.
* **🗑️ Smart Post Management:** Users can view all posts in a unified feed, like posts in real-time, and securely delete their own posts using an intuitive context menu.
* **👤 Dynamic User Profile:** Dedicated profile screen displaying user metadata, total post metrics, and a clean grid layout of the user's personal uploads.
* **🎨 Modern UI/UX:** Built entirely with **Jetpack Compose** and Material 3, featuring a custom dark purple aesthetic (`#120E24` to `#07060F`), gradient borders, circular avatars, and a pulsing splash screen.

---
<img width="253" height="493" alt="Screenshot 2026-08-01 at 8 52 09 PM" src="https://github.com/user-attachments/assets/18cbd77d-0904-4f58-9130-1764217b5005" />
<img width="273" height="500" alt="Screenshot 2026-08-01 at 8 52 20 PM" src="https://github.com/user-attachments/assets/6dc5d5b0-65c6-4966-a9d8-dd29df4a5181" />
<img width="266" height="493" alt="Screenshot 2026-08-01 at 8 52 51 PM" src="https://github.com/user-attachments/assets/2b92a9c8-860b-4d2b-8723-8a9e15c24338" />
<img width="224" height="374" alt="Screenshot 2026-08-01 at 8 53 09 PM" src="https://github.com/user-attachments/assets/be63f16d-6155-497b-8de2-d68967e105d8" />
<img width="225" height="362" alt="Screenshot 2026-08-01 at 8 53 19 PM" src="https://github.com/user-attachments/assets/2d285d0f-ae84-4bd7-b77e-e8d0fe1d4190" />



## 🛠️ Tech Stack & Architecture

PicPulse follows clean code architecture principles, employing the **MVVM (Model-View-ViewModel)** pattern combined with a Repository structure.

| Technology / Library | Role in PicPulse |
| --- | --- |
| **Kotlin** | Core programming language for app logic and backend communication. |
| **Jetpack Compose** | Modern declarative UI toolkit replacing traditional XML layouts. |
| **Firebase Auth** | Manages user credentials, secure login tokens, and session states. |
| **Firebase Firestore** | NoSQL cloud database storing post metadata (caption, image URL, likes, timestamps). |
| **Cloudinary API** | Third-party cloud storage service handling image hosting via REST requests. |
| **Coil** | Asynchronous image loading and caching library optimized for Compose. |
| **Kotlin Coroutines** | Manages background threading (`Dispatchers.IO`) for network and database operations. |

---

## 📂 Project Architecture & Data Flow

```text
[ UI Layer (Jetpack Compose Screens) ]
         │
         ▼
[ ViewModel Layer (State Management) ]
         │
         ▼
[ Repository Layer (PostRepository / Auth) ]
         │
         ├───────────────────────┬───────────────────────┐
         ▼                       ▼                       ▼
  [ Firebase Auth ]    [ Firebase Firestore ]       [ Cloudinary API ]

```

1. **Splash Screen:** A 2-second animated pulse screen (`MainActivity`) verifies the active Firebase session and routes the user to either the `AuthScreen` or `MainContainerScreen`.
2. **Post Creation Flow:** The user picks an image from the device gallery $\rightarrow$ image is uploaded to Cloudinary $\rightarrow$ secure URL and metadata are saved to Firestore.
3. **Feed Synchronization:** Firestore snapshot listeners deliver updates in real-time to the `HomeScreen` and `ProfileScreen` without manual refreshes.

---

## ⚙️ Getting Started & Setup Instructions

To set up and run this project locally on your development machine, follow these steps:

### Prerequisites

* Android Studio (Koala, Iguana, or newer recommended)
* JDK 17 or higher
* An active Firebase project and a Cloudinary account

### Step 1: Clone the Repository

```bash
git clone https://github.com/Adityatripathilife/PicPulse.git

```

### Step 2: Open in Android Studio

Open Android Studio, select **Open**, and choose the cloned `PicPulse-Android` project folder. Let Gradle sync dependencies.

### Step 3: Configure Firebase

1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a new project named **PicPulse**.
3. Add an Android app with package name `com.example.picpulse`.
4. Download the **`google-services.json`** file and place it directly inside your project's `app/` directory (`app/google-services.json`).
5. Enable **Email/Password** authentication in the Firebase Console and create a **Cloud Firestore** database in test mode.

### Step 4: Configure Cloudinary

1. Create a free account on [Cloudinary](https://cloudinary.com/).
2. Note down your **Cloud Name** and create an **Unsigned Upload Preset**.
3. Update your credentials inside `PostRepository.kt`:
```kotlin
private const val CLOUD_NAME = "your_cloud_name"
private const val UPLOAD_PRESET = "your_upload_preset"

```



### Step 5: Run the App

Connect a physical Android device (with USB debugging enabled) or start an Android Emulator, then click the **Run ▶️** button in Android Studio.
