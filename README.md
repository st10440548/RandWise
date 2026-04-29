# RandWise 💰
> *Every rand. One plan.*

[![Build Status](https://github.com/YOUR_USERNAME/RandWise/actions/workflows/build.yml/badge.svg)](https://github.com/YOUR_USERNAME/RandWise/actions)

A personal budgeting Android app built in Kotlin for South African users. All amounts are displayed in South African Rand (ZAR / R).

---

## 📹 Demo Video
> **[Watch the demo on YouTube](https://www.youtube.com/watch?v=YOUR_VIDEO_ID)**  
> *(Update this link after uploading your demonstration video)*

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 Register & Login | Secure BCrypt-hashed password authentication with session persistence |
| 📂 Categories | Create, edit, and delete custom expense categories with colour coding |
| ➕ Add Expense | Log expenses with amount (ZAR), date, start/end time, description, category |
| 📷 Receipt Photo | Optionally attach a camera or gallery photo to any expense entry |
| 🎯 Budget Goals | Set minimum and maximum monthly rand budget goals using SeekBars |
| 📋 Expense List | View all expenses for a user-selectable period; tap receipts to view full size |
| 📊 Reports | Pie chart and table showing total spending per category for any period |
| 💾 Local Storage | All data persisted in SQLite via Android Room — works fully offline |
| 🏠 Dashboard | Live monthly progress bar with overspend warning and daily allowance |

---

## 🏗️ Architecture

```
RandWise/
├── data/
│   ├── model/          # Room entities: User, Category, Expense, BudgetGoal
│   ├── db/             # DAOs: UserDao, CategoryDao, ExpenseDao, BudgetGoalDao
│   └── repository/     # AppRepository — single source of truth
├── ui/
│   ├── auth/           # LoginActivity, RegisterActivity, AuthViewModel
│   ├── expenses/       # ExpensesFragment, AddExpenseFragment, ExpenseAdapter
│   ├── categories/     # CategoriesFragment, CategoriesViewModel, CategoryAdapter
│   ├── budget/         # BudgetFragment (SeekBar goals)
│   ├── reports/        # ReportsFragment (MPAndroidChart pie chart)
│   └── HomeFragment    # Dashboard with live budget progress
└── util/               # CurrencyUtils, DateUtils, SessionManager
```

**Pattern:** MVVM (Model–View–ViewModel) with LiveData and Kotlin Coroutines  
**Database:** Android Room (SQLite)  
**Navigation:** Jetpack Navigation Component with Safe Args  

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)
- **Database:** Room 2.6
- **UI:** Material Components 3, ViewBinding
- **Charts:** MPAndroidChart
- **Image loading:** Glide
- **Password hashing:** BCrypt (at.favre.lib)
- **Async:** Kotlin Coroutines + ViewModelScope
- **Navigation:** Jetpack Navigation + Safe Args

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### Build & Run
```bash
git clone https://github.com/YOUR_USERNAME/RandWise.git
cd RandWise
./gradlew assembleDebug
```
Then install the APK:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in Android Studio and run directly on a device/emulator.

---

## 🧪 Testing

### Unit Tests (JVM — no emulator needed)
```bash
./gradlew test
```
Tests cover: `CurrencyUtils` (ZAR conversion), `DateUtils` (period calculations)

### Instrumented Tests (requires device/emulator)
```bash
./gradlew connectedAndroidTest
```
Tests cover: `ExpenseDao` CRUD operations using an in-memory Room database

### CI/CD
GitHub Actions automatically builds the APK and runs unit tests on every push to `main`.  
See [`.github/workflows/build.yml`](.github/workflows/build.yml)

---

## 📱 Screenshots

> *(Add screenshots here after building the app)*

---

## 📋 Project Requirements Checklist

- [x] User registration and login with username/password
- [x] Create, edit, delete expense categories
- [x] Add expense entry (amount, date, start time, end time, description, category)
- [x] Optional receipt photo attachment (camera or gallery)
- [x] Set minimum and maximum monthly budget goals
- [x] View expense list for user-selectable period
- [x] Access receipt photos from the expense list
- [x] View total spending per category for a period
- [x] All data saved to local SQLite/Room database
- [x] Unit tests for core utilities
- [x] Instrumented Room database tests
- [x] GitHub Actions CI pipeline

---

## 📚 References

- Android Developers. (2025). *Room persistence library*. https://developer.android.com/training/data-storage/room
- Android Developers. (2025). *Navigation component*. https://developer.android.com/guide/navigation
- Android Developers. (2025). *ViewModel overview*. https://developer.android.com/topic/libraries/architecture/viewmodel
- Android Developers. (2025). *Camera photo basics*. https://developer.android.com/training/camera/photobasics
- BCrypt library. (2023). *at.favre.lib:bcrypt*. https://github.com/patrickfav/bcrypt
- MPAndroidChart. (2023). *PhilJay/MPAndroidChart*. https://github.com/PhilJay/MPAndroidChart
- Glide. (2024). *bumptech/glide*. https://github.com/bumptech/glide
- GitHub Marketplace. (2025). *Automated Build Android App with GitHub Action*. https://github.com/marketplace/actions/automated-build-android-app-with-github-action
- IMAD5112. (2025). *Github Actions build.yml example*. https://github.com/IMAD5112/Github-actions/blob/main/.github/workflows/build.yml

---

## 👤 Author

**RandWise** — BCAD Android Development Module, Part 2, 2025

---

## 📄 Licence

This project is submitted as academic coursework. All rights reserved.
