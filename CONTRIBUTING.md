# Contributing to SKG Event Organisers

Thank you for your interest in contributing to SKG Event Organisers. This document provides guidelines for contributing to the project.

## Project Structure

```
skg-event-organisers/
├── backend/                    # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/skg/eventorganisers/
│   │   │   │   ├── config/      # Security, CORS, OpenAPI config
│   │   │   │   ├── controller/ # REST controllers
│   │   │   │   ├── dto/         # Request/Response DTOs
│   │   │   │   ├── entity/      # JPA entities
│   │   │   │   ├── exception/   # Custom exceptions
│   │   │   │   ├── mapper/      # Entity-DTO mappers
│   │   │   │   ├── repository/  # Spring Data JPA repositories
│   │   │   │   ├── security/    # JWT, filters, user details
│   │   │   │   ├── service/     # Business logic interfaces
│   │   │   │   │   └── impl/    # Service implementations
│   │   │   │   └── util/        # Utility classes
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/ # Flyway migrations
│   │   └── test/                # Unit and integration tests
│   └── pom.xml
├── frontend/                   # React frontend
│   ├── src/
│   │   ├── components/          # Reusable UI components
│   │   ├── pages/              # Route-level pages
│   │   ├── services/           # API service layer
│   │   ├── stores/             # Zustand state stores
│   │   ├── routes/             # Protected route wrappers
│   │   ├── types/              # TypeScript definitions
│   │   └── utils/              # Utility functions
│   ├── index.html
│   ├── package.json
│   └── vite.config.ts
├── docs/                       # Documentation
│   ├── screenshots/
│   └── TEST_REPORT.md
├── prompts/                    # AI conversation exports
├── .gitignore
├── README.md
├── API_DOCUMENTATION.md
├── SYSTEM_ARCHITECTURE.md
└── DESIGN_SYSTEM.md
```

## Development Setup

### Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+
- PostgreSQL 14+
- Git

### Backend Setup

1. Clone the repository
2. Create PostgreSQL database: `CREATE DATABASE skg_event_organisers;`
3. Configure database connection in `backend/src/main/resources/application.yml`
4. Run backend: `cd backend && mvn spring-boot:run`
5. Access Swagger UI at `http://localhost:8080/swagger-ui.html`

### Frontend Setup

1. Navigate to frontend directory: `cd frontend`
2. Install dependencies: `npm install`
3. Run dev server: `npm run dev`
4. Access application at `http://localhost:5173`

## Coding Standards

### Backend (Java)

- Follow Java naming conventions (camelCase for variables, PascalCase for classes)
- Use constructor injection for dependencies
- Write meaningful Javadoc comments for public APIs
- Keep methods focused and small (single responsibility)
- Use DTOs for all API contracts (never expose entities)
- Handle exceptions appropriately with custom exception classes
- Use `@Transactional` annotations for service methods that modify data

### Frontend (TypeScript/React)

- Use functional components with hooks
- Define TypeScript interfaces for all data structures
- Follow React best practices (keys in lists, proper dependency arrays)
- Use Tailwind CSS for styling (follow design system)
- Keep components focused and reusable
- Use proper error boundaries
- Implement proper loading states

### Database

- Use Flyway for all schema changes
- Write descriptive migration names: `V{version}__{description}.sql`
- Use snake_case for all database identifiers
- Add appropriate indexes for query performance
- Use constraints for data integrity
- Never modify existing migrations (create new ones instead)

## Git Workflow

### Branch Naming

- `feature/` - New features
- `fix/` - Bug fixes
- `docs/` - Documentation updates
- `refactor/` - Code refactoring
- `test/` - Test additions or updates

### Commit Messages

Follow conventional commit format:

```
<type>(<scope>): <subject>

<body>

<footer>
```

Types:
- `feat` - New feature
- `fix` - Bug fix
- `docs` - Documentation changes
- `style` - Code style changes (formatting)
- `refactor` - Code refactoring
- `test` - Test additions or changes
- `chore` - Maintenance tasks

Examples:
```
feat(booking): add seat availability check before booking
fix(auth): resolve JWT token expiration issue
docs(readme): update installation instructions
```

## Testing

### Backend Tests

- Write unit tests for service layer logic
- Write integration tests for API endpoints
- Use MockMvc for HTTP layer testing
- Mock external dependencies (repositories, services)
- Test both happy paths and error scenarios
- Aim for high code coverage on business logic

### Frontend Tests

- Write tests for critical user flows
- Test component rendering and interactions
- Mock API responses for isolated testing
- Test error handling and loading states

## Pull Request Process

1. Fork the repository
2. Create a feature branch from `main`
3. Make your changes following coding standards
4. Write/update tests as needed
5. Update documentation if applicable
6. Ensure all tests pass
7. Submit a pull request with:
   - Clear description of changes
   - Reference to related issues
   - Screenshots for UI changes
   - Testing performed

## Code Review Guidelines

When reviewing code:
- Check for adherence to coding standards
- Verify test coverage
- Look for potential security issues
- Check for performance considerations
- Ensure documentation is updated
- Verify no breaking changes without version bump

## Issue Reporting

When reporting issues, include:
- Clear description of the problem
- Steps to reproduce
- Expected vs actual behavior
- Environment details (OS, browser, versions)
- Relevant logs or screenshots
- Possible solutions if known

## Security Considerations

- Never commit secrets or credentials
- Use environment variables for sensitive configuration
- Validate all user inputs
- Sanitize data to prevent injection attacks
- Keep dependencies updated
- Follow OWASP guidelines

## Performance Guidelines

- Use database indexes appropriately
- Avoid N+1 query problems
- Implement pagination for large datasets
- Cache frequently accessed data when appropriate
- Optimize frontend bundle size
- Use lazy loading for images and components

## Documentation

- Keep README.md up to date
- Document API changes in API_DOCUMENTATION.md
- Update architecture docs for structural changes
- Add inline comments for complex logic
- Maintain CHANGELOG for version history

## License

This project is developed by Shrikanth S Sanagoudar. All rights reserved.

## Contact

For questions or suggestions, please contact the project maintainer.
