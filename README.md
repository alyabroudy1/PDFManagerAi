# PDF Manager AI - Android Application

A modern, offline-first Android application for PDF document management, scanning, and AI-powered interaction. Built with Java, Room Database, and Material Design 3.

## Overview

**PDF Manager AI** is a comprehensive solution for managing PDF documents on Android devices. The app provides:

- **Document Scanning**: Capture multiple pages using the device camera and convert them to PDF
- **PDF Management**: Organize, search, and manage your PDF documents locally
- **Text Extraction**: Automatic OCR to extract text from scanned documents
- **AI Chat Interface**: Interact with your documents through an AI-powered chat interface
- **Offline-First**: All data is stored locally on the device with no internet required
- **Material Design 3**: Modern, intuitive UI following Android design guidelines

## Architecture

The application follows a clean, modular architecture with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                   UI Layer (Activities/Fragments)            │
│              (Material Design 3 Components)                  │
└─────────────────────────────────────────────────────────────┘
                            ↕
┌─────────────────────────────────────────────────────────────┐
│              ViewModel Layer (State Management)              │
│    (TimelineViewModel, DocumentDetailViewModel, etc.)       │
└─────────────────────────────────────────────────────────────┘
                            ↕
┌─────────────────────────────────────────────────────────────┐
│            Repository Layer (Single Source of Truth)         │
│              (DocumentRepository)                            │
└─────────────────────────────────────────────────────────────┘
                            ↕
┌─────────────────────────────────────────────────────────────┐
│         Data Layer (Room DB, File System, Services)          │
│  (Database, File Storage, PDF Processing, OCR, AI)          │
└─────────────────────────────────────────────────────────────┘
```

## Project Structure

```
PDFManagerAI/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/pdfmanagerai/
│   │   │   │   ├── activities/           # UI Activities
│   │   │   │   ├── fragments/            # UI Fragments
│   │   │   │   ├── viewmodels/           # ViewModels for state management
│   │   │   │   ├── repositories/         # Repository layer
│   │   │   │   ├── database/
│   │   │   │   │   ├── entities/         # Room database entities
│   │   │   │   │   ├── daos/             # Data Access Objects
│   │   │   │   │   └── AppDatabase.java  # Room database
│   │   │   │   ├── services/             # Background services
│   │   │   │   ├── utils/                # Utility classes
│   │   │   │   └── models/               # Data models
│   │   │   ├── res/
│   │   │   │   ├── layout/               # XML layout files
│   │   │   │   ├── values/               # Resources (strings, colors, styles)
│   │   │   │   ├── drawable/             # Drawable resources
│   │   │   │   ├── menu/                 # Menu resources
│   │   │   │   └── xml/                  # XML preferences
│   │   │   └── AndroidManifest.xml       # App manifest
│   │   ├── test/                         # Unit tests
│   │   └── androidTest/                  # Instrumented tests
│   ├── build.gradle                      # App-level build configuration
│   └── proguard-rules.pro                # ProGuard rules
├── build.gradle                          # Project-level build configuration
├── settings.gradle                       # Gradle settings
└── README.md                             # This file
```

## Database Schema

### Documents Table
Stores metadata for each scanned or uploaded PDF.

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER | Primary key, auto-incrementing |
| title | TEXT | User-editable document title |
| file_path | TEXT | Path to the PDF file |
| created_at | INTEGER | Creation timestamp |
| language | TEXT | Document language code |
| thumbnail_path | TEXT | Path to thumbnail image |
| group_id | INTEGER | Group ID for related documents |

### Parsed Content Table
Stores extracted text from PDFs.

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER | Primary key, auto-incrementing |
| document_id | INTEGER | Foreign key to documents |
| content | TEXT | Extracted and editable text |
| status | TEXT | Parsing status (PENDING/COMPLETED/FAILED) |

### Chat Messages Table
Stores conversation history.

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER | Primary key, auto-incrementing |
| document_id | INTEGER | Foreign key to documents |
| sender | TEXT | Message sender (USER/AI) |
| message | TEXT | Message content |
| timestamp | INTEGER | Message timestamp |

## Key Features

### 1. Document Scanning
- Capture multiple pages using the device camera
- Auto-crop and perspective correction
- Convert to high-quality PDF
- Automatic thumbnail generation

### 2. PDF Management
- View all documents in a timeline
- Search and filter documents
- Organize documents into groups
- Edit document titles and metadata

### 3. Text Extraction
- Automatic OCR using Tesseract
- Support for multiple languages
- Editable extracted text
- Language detection

### 4. AI Chat Interface
- Ask questions about your documents
- Get summaries of document content
- Translate documents
- Draft replies to documents
- Context-aware responses

### 5. Offline-First
- All data stored locally
- No internet connection required
- Automatic syncing (when implemented)
- Privacy-focused design

## Technologies Used

### Core Android Libraries
- **AndroidX**: Modern Android development libraries
- **Material Components**: Material Design 3 UI components
- **Lifecycle**: ViewModel, LiveData for state management
- **Room**: Local database for data persistence

### PDF and OCR
- **PDFBox**: PDF text extraction and manipulation
- **Tesseract**: Optical Character Recognition (OCR)

### Image Processing
- **OpenCV**: Advanced image processing and document detection
- **CameraX**: Modern camera API

### Networking
- **OkHttp**: HTTP client for API calls
- **Gson**: JSON serialization/deserialization

### Other
- **Timber**: Logging library
- **Coroutines**: Asynchronous programming

## Getting Started

### Prerequisites
- Android Studio Flamingo or later
- Android SDK 28 or higher
- Java 17 or later

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/PDFManagerAI.git
   cd PDFManagerAI
   ```

2. **Open in Android Studio**
   - File → Open → Select the PDFManagerAI folder
   - Android Studio will automatically sync Gradle files

3. **Configure SDK**
   - Ensure Android SDK 34 is installed
   - Update SDK paths if necessary in local.properties

4. **Build the project**
   ```bash
   ./gradlew build
   ```

5. **Run on emulator or device**
   - Connect an Android device or start an emulator
   - Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

## Development Phases

### Phase 1: Architecture & Design ✅
- High-level architecture design
- UI/UX wireframes
- Database schema

### Phase 2: Project Setup ✅
- Android project structure
- Gradle configuration
- Dependencies

### Phase 3: Database & Repository ✅
- Room database entities
- DAOs (Data Access Objects)
- Repository pattern implementation

### Phase 4: Document Scanning (In Progress)
- Camera integration
- Frame capture and processing
- PDF generation from scanned pages

### Phase 5: PDF Parsing & OCR (In Progress)
- PDF text extraction
- OCR implementation
- Image processing

### Phase 6: UI Implementation (In Progress)
- Timeline screen
- Document detail screen
- Chat interface

### Phase 7: AI Chat Integration (In Progress)
- AI stub implementation
- Chat message handling
- Document interaction features

### Phase 8: Testing & Finalization (Pending)
- Unit tests
- Integration tests
- Performance optimization

## Key Classes

### Activities
- **TimelineActivity**: Main screen displaying all documents
- **DocumentDetailActivity**: Detailed view of a single document
- **ScanActivity**: Camera interface for scanning documents
- **SettingsActivity**: App settings and preferences

### ViewModels
- **TimelineViewModel**: Manages timeline screen state
- **DocumentDetailViewModel**: Manages document detail screen state
- **ScanViewModel**: Manages scan screen state

### Repository
- **DocumentRepository**: Single source of truth for all data operations

### Database
- **AppDatabase**: Room database instance
- **DocumentDAO**: Document database operations
- **ParsedContentDAO**: Parsed content operations
- **ChatMessageDAO**: Chat message operations

### Services
- **PDFProcessingService**: PDF text extraction
- **OCRService**: Optical character recognition

### Utilities
- **FileUtils**: File operations and management
- **ImageProcessingUtils**: Image transformations
- **AIHelper**: AI-related operations (stub)

## Configuration

### Permissions
The app requires the following permissions:
- `CAMERA`: For document scanning
- `READ_EXTERNAL_STORAGE`: For accessing files
- `WRITE_EXTERNAL_STORAGE`: For saving documents
- `INTERNET`: For future API integration

### Settings
User preferences are managed through:
- **Language**: Select preferred language
- **Theme**: Light/Dark/System default
- **Storage**: Manage app storage and cache

## Testing

### Unit Tests
Located in `app/src/test/java/com/pdfmanagerai/`

Run tests:
```bash
./gradlew test
```

### Instrumented Tests
Located in `app/src/androidTest/java/com/pdfmanagerai/`

Run tests:
```bash
./gradlew connectedAndroidTest
```

## Building for Release

1. **Generate signed APK**
   - Build → Generate Signed Bundle/APK
   - Select APK and follow the wizard

2. **ProGuard Configuration**
   - Rules are defined in `app/proguard-rules.pro`
   - Automatically applied in release builds

3. **Version Management**
   - Update `versionCode` and `versionName` in `app/build.gradle`

## Performance Optimization

- **Database**: Indexed queries for fast searches
- **Images**: Lazy loading and thumbnail generation
- **Threading**: Background threads for heavy operations
- **Memory**: Proper bitmap handling and recycling

## Security Considerations

- All data stored locally (no cloud sync)
- No sensitive data in logs
- ProGuard obfuscation for release builds
- Secure file storage using app-specific directories

## Future Enhancements

- Cloud synchronization
- Real AI integration (Gemma 3, GPT, Claude)
- Advanced document recognition
- Handwriting recognition
- Multi-language support improvements
- Backup and restore functionality
- Sharing and collaboration features

## Troubleshooting

### Build Issues
- Clean and rebuild: `./gradlew clean build`
- Invalidate caches: File → Invalidate Caches in Android Studio
- Update Gradle: `./gradlew wrapper --gradle-version=8.0`

### Runtime Issues
- Check logcat for error messages
- Ensure all permissions are granted
- Verify camera is available on device
- Check storage space availability

## Contributing

Contributions are welcome! Please follow these guidelines:
1. Create a feature branch
2. Make your changes
3. Add tests for new features
4. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues, questions, or suggestions, please open an issue on GitHub or contact the development team.

## Acknowledgments

- Material Design 3 for UI guidelines
- PDFBox for PDF processing
- Tesseract for OCR functionality
- OpenCV for image processing
- Android team for excellent libraries and documentation

---

**Last Updated**: November 14, 2025
**Version**: 1.0.0
