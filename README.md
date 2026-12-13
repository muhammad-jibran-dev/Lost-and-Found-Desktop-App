# 🔍 Lost & Found Desktop Application

A full-stack JavaFX desktop application built to help students and administrators report, track, and claim lost and found items seamlessly, backed by a live **TiDB Cloud (MySQL)** database.

## ✨ Key Features
- **User & Admin Authentication:** Secure login and registration system with role-based access (Student & Security Admin).
- **Post Lost & Found Items:** Upload item details, category, location, date, images, and security verification questions.
- **Claim Verification System:** Users can claim found items by answering verification questions, reviewed by the admin.
- **Cloud Database Integration:** Real-time data storage and image handling (`MEDIUMBLOB`) using TiDB Cloud with SSL security.
- **Standalone Windows Installer:** Packaged with `jpackage` and WiX Toolset—runs on any Windows PC without requiring JDK or MySQL installation.

## 🛠️ Tech Stack
- **Language:** Java 17+
- **UI Framework:** JavaFX & Scene Builder (FXML + CSS)
- **Database:** TiDB Cloud (MySQL compatible) via JDBC
- **Build & Packaging:** Maven, Maven Shade Plugin, `jpackage`, WiX Toolset v3

## 📥 Download & Run (Windows)
1. Go to the **[Releases](https://github.com)** section on the right.
2. Download **`LostAndFound-1.0.exe`**.
3. Run the installer and launch the app directly from your Desktop or Start Menu!
