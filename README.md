# Personal Finance Tracker App

An Android application to manage personal finances by tracking income, expenses, and savings goals. The app focuses on simplicity, usability, and clean architecture.

\---

## Features

### Transaction Management

* Add, edit, and delete transactions
* Categorize transactions (e.g., Food, Travel)
* Support for Income and Expense types
* Transactions displayed in a sorted list

### Dashboard

* Displays total balance, income, and expenses
* Shows recent transactions for quick overview

### Savings Goal

* User-defined savings target
* Progress calculated dynamically based on transactions (Income - Expense)
* Displays current savings and remaining amount

### Insights

* Total spending overview
* Highest spending category
* Summary of financial activity

\---

## Tech Stack

* Kotlin
* Jetpack Compose
* Room Database
* DataStore Preferences
* Dependency Injection
* Navigation Compose (Type-safe)

\---

## Architecture

The app follows MVVM architecture:

* UI Layer: Built using Jetpack Compose
* ViewModel: Handles state
* Data Layer: Room database and DataStore
* Domain Layer: Handles business logic

\---

## Key Decisions

* Room Database is used for reliable local data persistence
* DataStore is used for storing user preferences such as savings goal
* UI is designed to be minimal and easy to use

\---

## Future Improvements



* Cloud sync support
* UI enhancements
* Dark mode
* Notification support
* Adding more categories

\---

## Demo

https://drive.google.com/file/d/15GXdFxlWsGWQvnCxZ219oiUfWYasu28F/view?usp=sharing

\---

## Author

Anuj Sinha  
Android Developer (Kotlin, Jetpack Compose)

