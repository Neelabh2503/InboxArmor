# 🛡️ InboxArmor

**InboxArmor** is a smart email security application that helps users detect phishing and scam emails in real-time. By connecting your email account, InboxArmor analyzes incoming messages and assigns a **confidence score (0–100)** indicating the likelihood of the email being malicious.

> 🔴 Higher score ⇒ Higher probability of phishing/scam
> 🟢 Lower score ⇒ Safer email

---

## 🚀 Features

* 📩 **Email Integration**

  * Securely connect your email account
  * Fetch and display emails within the app

* 🧠 **Intelligent Email Analysis**

  * Automated scanning of email content
  * Detection of phishing patterns and suspicious signals

* 📊 **Confidence Scoring System**

  * Score between **0–100**
  * Helps users quickly assess risk level

* 🧾 **Explainable Results**

  * Provides **reasoning** behind the confidence score
  * Suggests actions to the user (e.g., avoid links, verify sender)
  * Highlights **suspicious or scam-like parts** in the email

* ⚡ **Real-Time Processing**

  * Instant analysis on fetched emails

* 📱 **Progressive Web App (PWA)**

  * Installable on devices
  * Works across platforms (mobile, desktop)

---

## 🖼️ Application Preview

### 🚀 Splash Screen

The first screen displayed when the application launches.

![Splash Screen](Assets/img/Splash.jpeg)

---

## 🗄️ Database Schema

The following diagram represents the database structure used in InboxArmor.

![Database Schema](Assets/img/DBSchema.png)

---

## 🏗️ Tech Stack

### Backend

* **Spring Boot**

  * REST API development
  * Email processing and analysis logic

### Frontend

* **TypeScript**
* **JavaScript**

  * Responsive UI
  * Seamless interaction with backend APIs

---

## 🔐 How It Works

1. User connects their email account
2. InboxArmor fetches emails securely
3. Each email is analyzed using detection logic
4. A **confidence score** is generated
5. The system also:

   * Explains *why* the email is risky
   * Highlights suspicious content
   * Provides actionable suggestions
6. Emails are displayed along with their risk level

---

## 🌐 Usage

1. Launch the application
2. Connect your email account
3. View your inbox inside InboxArmor
4. Check the **confidence score** for each email
5. Review reasoning & highlighted suspicious parts
6. Avoid interacting with high-risk emails

---

## 📌 Project Note

This project is a **rework and enhancement** of:

👉 https://github.com/Neelabh1929/Aegis-Secure

### Key Improvements over AegisSecure:

* 🔄 Migrated to **modern tech stack**
* 🏗️ Improved backend architecture using Spring Boot
* 🌐 Converted from an **Android application → Progressive Web App (PWA)**
* 📈 Enhanced scalability and accessibility across platforms

---

## 🎯 Future Enhancements

* 🤖 Advanced ML-based phishing detection
* 🔔 Real-time alerts & notifications
* 📬 Multi-email account support
* 📊 Detailed analytics dashboard

---

## 👤 Author

**Neelabh Rana**

---
