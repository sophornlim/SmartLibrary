# Integration Plan: SmartLibrary Frontend with Library-App Backend

The goal is to transition the current SmartLibrary Android application from a local-only Room database to a networked application integrated with the [library-app](https://github.com/RatanakDev/library-app.git) backend.

## User Review Required

> [!IMPORTANT]
> **Backend URL**: I am assuming a default local URL (`http://10.0.2.2:8080/api/v1`) for the Android Emulator. Please provide the actual backend URL if it is different.
> **Authentication**: The backend uses JWT. I will implement a `SessionManager` to store the token in `SharedPreferences`.

## Proposed Changes

### 1. Project Configuration

#### [MODIFY] [build.gradle.kts](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/build.gradle.kts)
- Add Retrofit, Gson, and OkHttp dependencies.

#### [MODIFY] [AndroidManifest.xml](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/AndroidManifest.xml)
- Add `<uses-permission android:name="android.permission.INTERNET" />`.

### 2. Data Layer (Network)

#### [NEW] [ApiModels.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/api/ApiModels.kt)
- Define `MessageResponse<T>`, `AuthResponse`, `BookResponse`, `CategoryResponse`, `UserResponse`.
- Define `LogInRequest`, `BookRequest`, `BorrowsBookRequest`.

#### [NEW] [LibraryApi.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/api/LibraryApi.kt)
- Retrofit interface for:
    - `POST /auth/login`
    - `GET /books`
    - `GET /books/code/{code}`
    - `GET /books/search`
    - `POST /books` (Admin)
    - `PUT /books/{id}` (Admin)
    - `DELETE /books/{id}` (Admin)
    - `POST /borrows`
    - `GET /borrows/user/{userId}`

#### [NEW] [RetrofitClient.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/api/RetrofitClient.kt)
- Setup Retrofit with OkHttpClient and an Auth Interceptor.

#### [NEW] [SessionManager.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/util/SessionManager.kt)
- Helper class to manage JWT tokens and user profile.

### 3. Application Logic Integration

#### [MODIFY] [LoginActivity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/LoginActivity.kt)
- Change login logic to use `LibraryApi.login()`.
- Store token and user details in `SessionManager`.

#### [MODIFY] [BookListActivity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/BookListActivity.kt)
- Change data fetching from `BookDao` to `LibraryApi.getBooks()`.
- Implement searching using the backend search endpoint.

#### [MODIFY] [BookDetailActivity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/BookDetailActivity.kt)
- Fetch specific book details from the API.
- Implement "Borrow" functionality if applicable.

## Verification Plan

### Automated Tests
- I will verify the code compiles and the new models match the backend DTOs.

### Manual Verification
- Deploy to an emulator and test the Login flow with a mock server or actual backend if reachable.
- Verify book list is populated from the API.
- Verify search functionality works with network calls.
