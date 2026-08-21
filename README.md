# PawBuddy

PawBuddy is an Android application developed to help dog owners manage different aspects of their dog's daily care in one place. The application includes features for managing a dog's profile and health records, following training guides, tracking walks, and participating in community events.

The project was developed as part of the Mobile Software Development module and demonstrates Android development concepts including Kotlin, Room database persistence, RecyclerView, multiple activities, user input, navigation, and communication between activities.

## Main Features

### Dog Profile

The Home page displays the dog's main profile information and acts as the starting point of the application. A bottom navigation bar provides access to the main sections of PawBuddy: Home, Health, Training, Walks, and Events.

### Health Records

The Health Records section allows users to manage important information related to their dog's health.

Users can add and view records such as vaccinations and other health-related information. Input screens are provided for entering new data, and the information is stored locally using the Room database.

Using Room ensures that saved health information remains available after navigating away from the screen or restarting the application.

### Training Guides

The Training section provides four training modules:

* Basic Obedience – Sit
* Basic Obedience – Stay
* Leash Training
* Recall Training – Come

Each module contains a series of steps with instructions, descriptions, and practical training tips.

When a user completes a step, the module progress and progress bar are updated. The completed progress is stored using Room, allowing the application to restore the user's progress after changing screens or restarting the application.

An Undo Last Step function is also available. This allows the user to reverse the most recently completed training step if it was marked as completed accidentally.

The Training feature also demonstrates the use of `ActivityResultLauncher`. `TrainingGuidesActivity` launches `TrainingModuleActivity`, and the updated training progress is returned to the previous activity when the user exits the module.

### Walk Tracking

The Walks section provides functionality for managing the dog's walking activity. It allows the user to record and review information related to walks and helps maintain a history of the dog's physical activity.

### Community Events

The Community Events section allows users to browse available dog-related events and open individual events to view additional information.

Users can choose to join events, and their participation is stored locally using Room. This allows the application to remember which events the user has joined.

## Local Database

PawBuddy uses the Android Room persistence library for local data storage.

The database is managed through `AppDatabase` and contains multiple entities used by different parts of the application, including:

* `HealthRecordEntity`
* `EventJoinEntity`
* `TrainingModuleEntity`

Data access is handled through Room DAO interfaces.

The application demonstrates the required database operations:

* `INSERT` for adding information to the database
* `SELECT` for retrieving saved information
* `UPDATE` for modifying existing information, including training progress
* `DELETE` for removing stored information

Room provides persistent local storage, meaning that important application data remains available when activities are recreated or the application is restarted.

## Lists and RecyclerView

The application contains list screens for displaying stored and structured information.

RecyclerView is used where appropriate to display collections of data efficiently and provide users with an organized way of viewing saved information.

## ActivityResultLauncher

`ActivityResultLauncher` is implemented in the Training feature.

`TrainingGuidesActivity` opens `TrainingModuleActivity`, where the user can complete training steps. When the user returns to the Training Guides screen, the updated number of completed steps is returned and the interface is refreshed accordingly.

## Additional Android Features

In addition to the main assignment requirements, PawBuddy contains additional functionality and interface features, including:

* Bottom navigation
* Progress bars
* Progress animations
* Multiple activities
* Dynamic interface updates
* Interactive training steps
* Persistent training progress
* Undo functionality
* Community event participation
* Custom layouts and drawable resources

These features were included to improve both the functionality and usability of the application.

## Technologies Used

* Kotlin
* Android Studio
* Android SDK
* Room Database
* RecyclerView
* Material Design Components
* Kotlin Coroutines
* ActivityResultLauncher

## Application Structure

The five main areas of the application are:

**Home | Health | Training | Walks | Events**

The bottom navigation bar provides consistent navigation between these sections.

## Assignment Requirements

PawBuddy was developed to meet the technical requirements of the Mobile Software Development assignment. The application includes:

* Input screens for entering data
* Local data storage using Room
* List screens
* RecyclerView
* `INSERT`, `SELECT`, `UPDATE`, and `DELETE` database operations
* Multiple additional screens
* Persistent application data
* `ActivityResultLauncher`
* Additional Android functionality beyond the minimum specification
* A consistent and usable interface
* Multiple Room entities and DAOs

## Running the Application

1. Open the PawBuddy project in Android Studio.
2. Allow Gradle to synchronize the project.
3. Select an Android emulator or connect an Android device.
4. Build and run the application.
5. The required local Room database is created and managed by the application.

The application does not require an external server for its local persistent data.

## Project Purpose

PawBuddy was developed as part of the Mobile Software Development module.

The project provided practical experience with Android application development, including Kotlin programming, Room databases, RecyclerView, persistent storage, navigation, user input, dynamic interfaces, and communication between activities.

The final application combines these concepts into a practical mobile application designed to help dog owners organize information related to their dog's health, training, exercise, and activities.
