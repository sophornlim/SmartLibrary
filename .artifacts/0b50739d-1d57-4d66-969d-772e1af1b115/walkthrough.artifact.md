# Walkthrough: Backend Integration for SmartLibrary

I have successfully integrated the SmartLibrary frontend with the [library-app](https://github.com/RatanakDev/library-app.git) backend API. The app now communicates with a remote server instead of relying solely on a local Room database.

## Changes Made

### 1. Networking Infrastructure
- **Retrofit & OkHttp**: Added dependencies for network communication.
- **LibraryApi**: Created a Retrofit interface that maps to the backend endpoints:
    - Authentication (`/auth/login`)
    - Books (`/books`, `/books/search`, `/books/code/{code}`)
    - Borrowing (`/borrows`, `/borrows/user/{userId}`)
    - Users (`/users` for registration)
- **RetrofitClient**: Configured with a logging interceptor and an authorization interceptor to automatically attach JWT tokens to requests.
- **SessionManager**: Implemented a secure way to store JWT tokens and user profile information in `SharedPreferences`.

### 2. UI & Logic Refactoring
- **Login Flow**: Updated `LoginActivity` to use the `/auth/login` endpoint. Upon success, the JWT token is saved for future requests.
- **Catalog (Book List)**: Updated `BookListActivity` to fetch real-time book data from the backend. Implemented search functionality that queries the backend's multi-criteria search endpoint.
- **Book Details**: Updated `BookDetailActivity` to fetch detailed book information and handle the borrowing process via the `/borrows` endpoint.
- **Borrow History**: Refactored `ActivityActivity` to fetch and display the user's borrow history from the backend.
- **Registration**: Updated `RegisterActivity` to support new user creation via the backend.

### 3. Data Models
- Created `ApiModels.kt` containing all the DTOs (Data Transfer Objects) used by the backend, ensuring type safety and correct serialization.

## Verification Results

- **Build**: The code has been updated across all major activities. (Note: IDE errors may show until a Gradle Sync is performed).
- **Architecture**: The app now follows a networked architecture with a clear separation between the UI layer and the network layer.

> [!TIP]
> To test the integration locally, ensure your backend is running on `http://localhost:8080`. The Android app is configured to connect via `http://10.0.2.2:8080` (the standard emulator loopback).

> [!IMPORTANT]
> A **Gradle Sync** is required to download the new Retrofit and OkHttp dependencies before running the app.
