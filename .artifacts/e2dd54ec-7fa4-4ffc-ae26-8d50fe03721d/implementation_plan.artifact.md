# Implementation Plan - Fix Book Cover Upload

Enable the ability to upload book cover photos from the "Add New Book" screen.

## User Review Required

> [!IMPORTANT]
> I will be adding a new dependency for **Supabase Storage** to your project. This will allow the app to securely upload images to your Supabase cloud storage.
>
> You will need to ensure that a bucket named `book-covers` exists in your **Supabase Dashboard** -> **Storage** with public read access.

## Proposed Changes

### [Dependencies & Infrastructure]

#### [MODIFY] [app/build.gradle.kts](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/android/app/build.gradle.kts)
- Add `io.github.jan-tennert.supabase:storage-kt` to the dependencies.

#### [MODIFY] [SupabaseClient.kt](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/data/api/SupabaseClient.kt)
- Install the `Storage` module in the Supabase client initialization.

### [UI Enhancement]

#### [MODIFY] [activity_manage_book.xml](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/android/app/src/main/res/layout/activity_manage_book.xml)
- Add an `ImageView` inside `cardBookCover` to show a preview of the selected image.
- Keep the "Upload Cover" placeholder text but hide it once an image is selected.

### [Logic Implementation]

#### [MODIFY] [ManageBookActivity.kt](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/android/app/src/main/java/com/smartlibrary/ManageBookActivity.kt)
- Implement an image picker using `ActivityResultLauncher`.
- Add a click listener to `cardBookCover` to open the image picker.
- Implement the upload logic to send the selected image to Supabase Storage.
- Update the book saving logic to include the new image URL.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:assembleDebug`.

### Manual Verification
- Go to the "Add New Book" screen.
- Click on the "Upload Cover" card.
- Select an image from the gallery.
- Verify the image appears in the preview.
- Save the book and verify it appears with the correct cover in the Catalog.
