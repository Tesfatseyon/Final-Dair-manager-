# 📖 Diary Manager (JavaFX)

A modern diary management application built with **JavaFX**.  
It provides an intuitive GUI for writing, saving, browsing, and searching diary entries, with support for light/dark themes and navigation icons.

---

##  Features

- 📝 **Editor View** – Write new diary entries with a clean text editor.
- 📂 **Browser View** – Browse all saved entries in a list, open or delete them.
- 🔍 **Search View** – Search entries by keyword and open results instantly.
- 🎨 **Theme Toggle** – Switch between light and dark modes.
- 🖼️ **Icon Support** – Navigation buttons enhanced with PNG icons for a modern look.
- ⚡ **Async File Loading** – Entries are loaded in the background for smooth performance.

---

## 🛠️ Tech Stack

- **Java 23+**
- **JavaFX 25**
- **Eclipse IDE** (development)
- **FXML** for UI layout
- **CSS** for styling
- **GitHub** for version control

---

## 📂 Project Structure

DiaryManager/
├─ src/main/java/
│   ├─ app/DiaryApp.java
│   ├─ controller/
│   │   ├─ DashboardController.java
│   │   ├─ EditorController.java
│   │   ├─ BrowserController.java
│   │   └─ SearchController.java
│   ├─ model/DiaryRepository.java
│   ├─ service/FileService.java
│   ├─ service/ThemeService.java
│   └─ util/DialogUtil.java
├─ src/main/resources/
│   ├─ fxml/
│   │   ├─ dashboard.fxml
│   │   ├─ editor.fxml
│   │   ├─ browser.fxml
│   │   └─ search.fxml
│   ├─ icons/
│   │   ├─ editor.png
│   │   ├─ browser.png
│   │   ├─ search.png
│   │   └─ theme.png
│   └─ css/styles.css
└─ README.md

