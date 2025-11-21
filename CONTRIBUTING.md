# Contributing to PDF Manager AI

Thank you for your interest in contributing to PDF Manager AI! This document provides guidelines and instructions for contributing to the project.

## Code of Conduct

We are committed to providing a welcoming and inspiring community for all. Please read and follow our Code of Conduct:

- Be respectful and inclusive
- Welcome newcomers and help them get started
- Focus on what is best for the community
- Show empathy towards other community members
- Be patient and understanding

## How to Contribute

### Reporting Bugs

Before creating a bug report, please check the issue list to avoid duplicates.

When creating a bug report, include:
- Clear and descriptive title
- Detailed description of the issue
- Steps to reproduce the problem
- Expected behavior
- Actual behavior
- Screenshots or error logs if applicable
- Device information (model, Android version)
- App version

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion, include:
- Clear and descriptive title
- Detailed description of the suggested enhancement
- Possible implementation approach
- Examples of similar features in other applications

### Pull Requests

1. **Fork the repository**
   ```bash
   git clone https://github.com/yourusername/PDFManagerAI.git
   cd PDFManagerAI
   ```

2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make your changes**
   - Follow the code style guidelines
   - Add or update tests as needed
   - Update documentation if necessary

4. **Commit your changes**
   ```bash
   git add .
   git commit -m "Add descriptive commit message"
   ```

5. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

6. **Create a Pull Request**
   - Provide a clear description of the changes
   - Reference related issues
   - Ensure all tests pass
   - Request review from maintainers

## Development Guidelines

### Code Style

- Follow Android naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Keep methods focused and small (single responsibility)
- Use proper access modifiers (private, protected, public)

### Naming Conventions

```java
// Classes: PascalCase
public class TimelineActivity { }

// Methods: camelCase
public void loadDocuments() { }

// Variables: camelCase
int documentId = 1;

// Constants: UPPER_SNAKE_CASE
private static final int MAX_FILE_SIZE = 10485760;

// Resources: snake_case
activity_timeline.xml
```

### Code Quality

- Write clean, readable code
- Avoid code duplication (DRY principle)
- Use meaningful comments for complex logic
- Keep classes focused (single responsibility principle)
- Use design patterns appropriately

### Testing

- Write unit tests for new features
- Aim for at least 80% code coverage
- Test edge cases and error scenarios
- Include integration tests for workflows
- Run all tests before submitting PR

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Run all tests
./gradlew testDebugUnitTest connectedAndroidTest
```

### Documentation

- Update README.md if adding new features
- Add JavaDoc comments for public APIs
- Update DEVELOPER_GUIDE.md for architecture changes
- Include comments for complex algorithms
- Document any new dependencies

### Git Commit Messages

- Use present tense ("Add feature" not "Added feature")
- Use imperative mood ("Move cursor to..." not "Moves cursor to...")
- Limit the first line to 72 characters
- Reference issues and pull requests liberally after the first line

Examples:
```
Add document summarization feature

- Implement AI-based summarization
- Add UI for summary display
- Add unit tests

Fixes #123
```

## Project Structure

When adding new features, follow the existing project structure:

```
app/src/main/java/com/pdfmanagerai/
├── activities/          # UI Activities
├── fragments/           # UI Fragments
├── adapters/            # RecyclerView Adapters
├── viewmodels/          # ViewModels
├── repositories/        # Repository layer
├── database/            # Room Database
│   ├── entities/        # Database entities
│   ├── daos/            # Data Access Objects
│   └── AppDatabase.java
├── services/            # Business logic services
└── utils/               # Utility classes
```

## Architecture Guidelines

### MVVM Pattern

Follow the Model-View-ViewModel pattern:

```
View (Activity/Fragment)
    ↓
ViewModel (State Management)
    ↓
Repository (Data Access)
    ↓
Database/Services (Data Source)
```

### Repository Pattern

Use the repository pattern for all data access:

```java
// Good: Using repository
viewModel.getDocuments().observe(this, documents -> {
    // Update UI
});

// Bad: Direct database access
database.getDocuments();
```

### Dependency Injection

Use constructor injection for dependencies:

```java
// Good
public class TimelineViewModel extends ViewModel {
    private DocumentRepository repository;
    
    public TimelineViewModel(DocumentRepository repository) {
        this.repository = repository;
    }
}

// Bad: Creating dependencies inside class
public class TimelineViewModel extends ViewModel {
    private DocumentRepository repository = new DocumentRepository();
}
```

## Review Process

1. **Automated Checks**
   - All tests must pass
   - Code style must conform to guidelines
   - No merge conflicts

2. **Code Review**
   - At least one maintainer review required
   - Constructive feedback on code quality
   - Discussion of design decisions

3. **Approval**
   - All comments must be addressed
   - All checks must pass
   - Ready for merge

## Development Workflow

### Setup Development Environment

1. Install Android Studio Flamingo or later
2. Install Android SDK 34
3. Clone the repository
4. Open in Android Studio
5. Sync Gradle files
6. Build the project

### Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Specific test class
./gradlew test --tests com.pdfmanagerai.viewmodels.TimelineViewModelTest

# With coverage
./gradlew testDebugUnitTest --coverage
```

### Building Release APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing configuration)
./gradlew assembleRelease
```

## Getting Help

- **Questions**: Open a discussion or issue
- **Documentation**: Check README.md and DEVELOPER_GUIDE.md
- **Community**: Join our community forum
- **Email**: contact@pdfmanagerai.com

## Recognition

Contributors will be recognized in:
- CONTRIBUTORS.md file
- Release notes
- Project documentation
- GitHub contributors page

## License

By contributing to PDF Manager AI, you agree that your contributions will be licensed under its MIT License.

## Additional Notes

- Be patient with review process
- Respond to feedback promptly
- Keep pull requests focused on single features
- Update documentation along with code changes
- Test on multiple devices before submission

Thank you for contributing to PDF Manager AI! Your efforts help make this project better for everyone.
