# Implementation Plan - Offline-First with Automatic Sync

Implement a dual-source data strategy where the app remains functional offline by using a local Room database, and automatically synchronizes data with the remote backend when an internet connection is available.

## User Review Required

> [!IMPORTANT]
> - **Conflict Resolution**: If the same record is modified both offline and on the server, the server version will currently overwrite the local version during the next sync (Last-Write-Wins on Server).
> - **ID Management**: New records created offline will use a temporary ID until synced with the backend.
> - **WorkManager**: We will use Android's WorkManager for reliable background synchronization, even if the app is closed.

## Proposed Changes

### Dependencies

#### [MODIFY] [build.gradle.kts](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/build.gradle.kts)
- Add `androidx.work:work-runtime-ktx` for background sync.

### Data Layer Enhancements

#### [NEW] [SyncStatus.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/SyncStatus.kt)
- Define `enum class SyncStatus { SYNCED, PENDING_INSERT, PENDING_UPDATE, PENDING_DELETE }`.

#### [MODIFY] [Book.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/entity/Book.kt)
- Add `syncStatus: SyncStatus` field.
- Change `id` to `Long` to match the backend.

#### [NEW] [BorrowEntity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/entity/BorrowEntity.kt)
- Create a local entity to track book borrowings.
- Include `syncStatus` to track if the borrow request has reached the server.

#### [MODIFY] [BookDao.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/dao/BookDao.kt)
- Add methods to get books that need syncing.

#### [NEW] [BorrowDao.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/dao/BorrowDao.kt)
- Interface for managing local borrow records.

#### [MODIFY] [LibraryDatabase.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/LibraryDatabase.kt)
- Add `BorrowDao`.

### Repositories

#### [NEW] [BookRepository.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/repository/BookRepository.kt)
- Logic for fetching books: Observe Local DB Flow -> Background fetch from Network -> Update Local DB.

#### [NEW] [BorrowRepository.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/repository/BorrowRepository.kt)
- Logic for borrowing: Save to Local DB (PENDING) -> Attempt immediate Sync -> Return success.

### Utilities

#### [NEW] [NetworkMonitor.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/util/NetworkMonitor.kt)
- LiveData/Flow to observe internet connectivity status.

### Sync Mechanism

#### [NEW] [SyncWorker.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/sync/SyncWorker.kt)
- WorkManager worker that pushes all `PENDING` records to the backend.

### UI Refactoring

#### [MODIFY] [BookListActivity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/BookListActivity.kt)
- Use `BookRepository` to observe data instead of calling API directly.

#### [MODIFY] [BookDetailActivity.kt](file:///D:/Software Engineering/Develop Mobile Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/BookDetailActivity.kt)
- Use `BorrowRepository` for borrow actions.

## Verification Plan

### Automated Tests
- Build the project to ensure all dependencies and mappings are correct.
- Verify `WorkManager` initialization.

### Manual Verification
1. **Offline Use**: Turn off internet. Open the app. Previously loaded books should still be visible.
2. **Offline Action**: Borrow a book while offline. It should show as "Borrowed (Pending Sync)".
3. **Sync**: Turn on internet. The borrow request should be automatically sent to the backend.
4. **Data Refresh**: Ensure the book list updates when new books are added to the backend and the app is online.
