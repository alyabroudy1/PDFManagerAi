# PDF Manager AI - Developer Guide

## Introduction

This guide provides comprehensive information for developers working on the PDF Manager AI project. It covers architecture, code organization, development workflows, and best practices.

## Table of Contents

1. [Project Structure](#project-structure)
2. [Architecture Overview](#architecture-overview)
3. [Development Setup](#development-setup)
4. [Code Organization](#code-organization)
5. [Key Components](#key-components)
6. [Database Schema](#database-schema)
7. [Development Workflow](#development-workflow)
8. [Testing](#testing)
9. [Performance Optimization](#performance-optimization)
10. [Troubleshooting](#troubleshooting)

## Project Structure

```
PDFManagerAI/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/pdfmanagerai/
│   │   │   │   ├── activities/
│   │   │   │   │   ├── TimelineActivity.java
│   │   │   │   │   ├── DocumentDetailActivity.java
│   │   │   │   │   ├── ScanActivity.java
│   │   │   │   │   └── SettingsActivity.java
│   │   │   │   ├── fragments/
│   │   │   │   │   ├── PDFViewerFragment.java
│   │   │   │   │   ├── ParsedContentFragment.java
│   │   │   │   │   └── ChatFragment.java
│   │   │   │   ├── adapters/
│   │   │   │   │   ├── DocumentListAdapter.java
│   │   │   │   │   ├── ChatMessageAdapter.java
│   │   │   │   │   ├── ScanFrameAdapter.java
│   │   │   │   │   └── DocumentDetailPagerAdapter.java
│   │   │   │   ├── viewmodels/
│   │   │   │   │   ├── TimelineViewModel.java
│   │   │   │   │   ├── DocumentDetailViewModel.java
│   │   │   │   │   └── ScanViewModel.java
│   │   │   │   ├── repositories/
│   │   │   │   │   └── DocumentRepository.java
│   │   │   │   ├── database/
│   │   │   │   │   ├── entities/
│   │   │   │   │   │   ├── Document.java
│   │   │   │   │   │   ├── ParsedContent.java
│   │   │   │   │   │   └── ChatMessage.java
│   │   │   │   │   ├── daos/
│   │   │   │   │   │   ├── DocumentDAO.java
│   │   │   │   │   │   ├── ParsedContentDAO.java
│   │   │   │   │   │   └── ChatMessageDAO.java
│   │   │   │   │   └── AppDatabase.java
│   │   │   │   ├── services/
│   │   │   │   │   ├── AIService.java
│   │   │   │   │   ├── DocumentScanner.java
│   │   │   │   │   ├── PDFProcessingService.java
│   │   │   │   │   ├── OCRService.java
│   │   │   │   │   ├── DocumentProcessor.java
│   │   │   │   │   ├── CameraFrameProcessor.java
│   │   │   │   │   ├── PDFGenerator.java
│   │   │   │   │   ├── ThumbnailGenerator.java
│   │   │   │   │   ├── PDFTextExtractor.java
│   │   │   │   │   ├── OCREngine.java
│   │   │   │   │   └── ImageEnhancer.java
│   │   │   │   └── utils/
│   │   │   │       ├── FileUtils.java
│   │   │   │       ├── ImageProcessingUtils.java
│   │   │   │       └── AIHelper.java
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── drawable/
│   │   │   │   ├── values/
│   │   │   │   ├── menu/
│   │   │   │   └── xml/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   │   └── java/com/pdfmanagerai/
│   │   └── androidTest/
│   │       └── java/com/pdfmanagerai/
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
├── gradle.properties
├── README.md
├── RELEASE_NOTES.md
├── DEVELOPER_GUIDE.md
├── LICENSE
└── .gitignore
```

## Architecture Overview

### MVVM Pattern

The application follows the Model-View-ViewModel (MVVM) architectural pattern:

```
┌─────────────────────────────────────┐
│   Activities & Fragments (View)     │
│   - TimelineActivity                │
│   - DocumentDetailActivity          │
│   - ScanActivity                    │
│   - SettingsActivity                │
└──────────────────┬──────────────────┘
                   │ Observes
                   ↓
┌─────────────────────────────────────┐
│   ViewModels (ViewModel)            │
│   - TimelineViewModel               │
│   - DocumentDetailViewModel         │
│   - ScanViewModel                   │
└──────────────────┬──────────────────┘
                   │ Uses
                   ↓
┌─────────────────────────────────────┐
│   Repository (Model)                │
│   - DocumentRepository              │
└──────────────────┬──────────────────┘
                   │ Accesses
                   ↓
┌─────────────────────────────────────┐
│   Data Sources                      │
│   - Room Database                   │
│   - File System                     │
│   - Services                        │
└─────────────────────────────────────┘
```

### Data Flow

```
User Interaction
    ↓
Activity/Fragment
    ↓
ViewModel (handles logic)
    ↓
Repository (data access)
    ↓
Database/Services (data source)
    ↓
LiveData (notifies UI)
    ↓
UI Update
```

## Development Setup

### Prerequisites

- Android Studio Flamingo or later
- Android SDK 34
- Java 17 or later
- Git for version control

### Initial Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/PDFManagerAI.git
   cd PDFManagerAI
   ```

2. **Open in Android Studio**
   - File → Open → Select PDFManagerAI folder
   - Android Studio will sync Gradle automatically

3. **Configure local.properties**
   ```properties
   sdk.dir=/path/to/android/sdk
   ```

4. **Build the project**
   ```bash
   ./gradlew build
   ```

5. **Run on emulator or device**
   ```bash
   ./gradlew installDebug
   ```

## Code Organization

### Activities

Activities are the entry points for user interaction. Each activity manages a specific screen.

**TimelineActivity**
- Main screen displaying all documents
- Implements search and filtering
- Handles document selection and deletion

**DocumentDetailActivity**
- Displays detailed view of a single document
- Manages ViewPager2 for tabs
- Coordinates between fragments

**ScanActivity**
- Camera interface for document scanning
- Manages frame capture and processing
- Handles PDF generation from frames

**SettingsActivity**
- User preferences and settings
- Language and theme selection
- Feature toggles

### Fragments

Fragments are reusable UI components used within activities.

**PDFViewerFragment**
- Displays PDF pages as images
- Handles page navigation and zoom
- Manages loading state

**ParsedContentFragment**
- Displays extracted text from OCR
- Allows text editing and saving
- Shows processing status

**ChatFragment**
- Chat message display
- Message input and sending
- AI response handling

### ViewModels

ViewModels manage UI state and business logic.

**TimelineViewModel**
```java
// Manages timeline screen state
- getDocuments(): LiveData<List<Document>>
- searchDocuments(String query)
- deleteDocument(int id)
- loadAllDocuments()
```

**DocumentDetailViewModel**
```java
// Manages document detail screen state
- loadDocument(int id)
- sendChatMessage(String message)
- updateParsedContent(String content, String status)
- getDocumentClassification(): String
- getDocumentSentiment(): String
```

**ScanViewModel**
```java
// Manages scan screen state
- addFrame(Bitmap frame)
- removeFrame(int index)
- savePDF(String title)
- getFrames(): LiveData<List<Bitmap>>
```

### Repository

The DocumentRepository provides a single source of truth for all data operations.

```java
// Document operations
getDocumentById(int id, Callback)
getAllDocuments(Callback)
insertDocument(Document, Callback)
updateDocument(Document)
deleteDocument(int id)

// Parsed content operations
getParsedContentByDocumentId(int id, Callback)
updateParsedContent(int id, String content, String status)

// Chat message operations
getChatMessagesByDocumentId(int id, Callback)
insertChatMessage(int documentId, ChatMessage, Callback)
```

### Services

Services handle business logic and heavy operations.

**AIService** - AI-powered document interaction
**DocumentScanner** - Scanning workflow orchestration
**PDFProcessingService** - PDF text extraction
**OCRService** - Optical character recognition
**DocumentProcessor** - Coordinates PDF and OCR processing
**CameraFrameProcessor** - Camera frame processing
**PDFGenerator** - PDF generation from frames
**ThumbnailGenerator** - Thumbnail creation
**PDFTextExtractor** - PDF text extraction
**OCREngine** - OCR engine management
**ImageEnhancer** - Image preprocessing

## Database Schema

### Document Entity

```java
@Entity(tableName = "documents")
public class Document {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    @ColumnInfo(name = "title")
    public String title;
    
    @ColumnInfo(name = "file_path")
    public String filePath;
    
    @ColumnInfo(name = "created_at")
    public long createdAt;
    
    @ColumnInfo(name = "language")
    public String language;
    
    @ColumnInfo(name = "thumbnail_path")
    public String thumbnailPath;
}
```

### ParsedContent Entity

```java
@Entity(tableName = "parsed_content",
    foreignKeys = @ForeignKey(entity = Document.class, parentColumns = "id", childColumns = "document_id"))
public class ParsedContent {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    @ColumnInfo(name = "document_id")
    public int documentId;
    
    @ColumnInfo(name = "content")
    public String content;
    
    @ColumnInfo(name = "status")
    public String status;
}
```

### ChatMessage Entity

```java
@Entity(tableName = "chat_messages",
    foreignKeys = @ForeignKey(entity = Document.class, parentColumns = "id", childColumns = "document_id"))
public class ChatMessage {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    @ColumnInfo(name = "document_id")
    public int documentId;
    
    @ColumnInfo(name = "sender")
    public String sender;
    
    @ColumnInfo(name = "content")
    public String content;
    
    @ColumnInfo(name = "timestamp")
    public long timestamp;
}
```

## Development Workflow

### Creating a New Feature

1. **Create a feature branch**
   ```bash
   git checkout -b feature/my-feature
   ```

2. **Implement the feature**
   - Add database entities if needed
   - Create or update ViewModels
   - Implement UI components
   - Add services if needed

3. **Write tests**
   - Unit tests for business logic
   - UI tests for user interactions

4. **Test thoroughly**
   - Test on multiple devices
   - Test edge cases
   - Test error scenarios

5. **Commit and push**
   ```bash
   git add .
   git commit -m "Add my-feature"
   git push origin feature/my-feature
   ```

6. **Create pull request**
   - Describe changes
   - Reference related issues
   - Request review

### Code Style

- Follow Android naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Keep methods focused and small
- Use proper access modifiers

### Naming Conventions

- **Classes**: PascalCase (e.g., TimelineActivity)
- **Methods**: camelCase (e.g., loadDocuments())
- **Variables**: camelCase (e.g., documentId)
- **Constants**: UPPER_SNAKE_CASE (e.g., MAX_FILE_SIZE)
- **Resources**: snake_case (e.g., activity_timeline.xml)

## Testing

### Unit Tests

Unit tests for business logic and utilities.

```bash
./gradlew test
```

### Instrumented Tests

UI and integration tests running on device/emulator.

```bash
./gradlew connectedAndroidTest
```

### Test Coverage

Aim for at least 80% code coverage for critical components:
- Services
- Repository
- ViewModels
- Utilities

## Performance Optimization

### Memory Management

- Use WeakReference for listeners
- Properly recycle bitmaps
- Close resources in finally blocks
- Use object pooling for frequently created objects

### Database Optimization

- Use indexes for frequently queried columns
- Batch operations for bulk inserts
- Use pagination for large result sets
- Close cursors properly

### UI Performance

- Use ViewPager2 for smooth transitions
- Implement pagination for lists
- Load images asynchronously
- Use DiffUtil for RecyclerView updates

### Threading

- Use Coroutines for asynchronous operations
- Avoid blocking the main thread
- Use background threads for heavy operations
- Properly handle thread cancellation

## Troubleshooting

### Build Issues

**Problem**: Gradle sync fails
**Solution**: 
- Clean: `./gradlew clean`
- Invalidate caches in Android Studio
- Update Gradle: `./gradlew wrapper --gradle-version=8.0`

**Problem**: Missing dependencies
**Solution**:
- Check internet connection
- Update build.gradle
- Run `./gradlew build --refresh-dependencies`

### Runtime Issues

**Problem**: App crashes on startup
**Solution**:
- Check logcat for error messages
- Verify all permissions are declared
- Check database initialization

**Problem**: Memory leaks
**Solution**:
- Use LeakCanary for detection
- Check listener registration/unregistration
- Verify bitmap recycling

**Problem**: Database errors
**Solution**:
- Check database schema
- Verify foreign key constraints
- Check data types and constraints

### Performance Issues

**Problem**: Slow OCR processing
**Solution**:
- Reduce image resolution
- Use image enhancement
- Implement progressive processing

**Problem**: Large memory usage
**Solution**:
- Implement pagination
- Use lazy loading
- Optimize bitmap sizes

## Best Practices

1. **Always use LiveData** for UI state
2. **Use Repository pattern** for data access
3. **Implement proper error handling** with user feedback
4. **Write unit tests** for critical components
5. **Use background threads** for heavy operations
6. **Properly manage resources** (close streams, recycle bitmaps)
7. **Follow Android naming conventions**
8. **Add JavaDoc comments** for public APIs
9. **Use ProGuard** for release builds
10. **Test on multiple devices** before release

## Resources

- [Android Developer Documentation](https://developer.android.com/)
- [Architecture Components Guide](https://developer.android.com/topic/architecture)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [LiveData Guide](https://developer.android.com/topic/libraries/architecture/livedata)
- [ViewModel Guide](https://developer.android.com/topic/libraries/architecture/viewmodel)

---

**Happy coding!** If you have questions or need clarification, please open an issue or contact the development team.
