
## Technology Stack

### Frontend
- **Angular** 19.2.5 - Modern web framework
- **TypeScript** 5.8.3 - Type-safe JavaScript
- **Angular Material** 19.2.16 - UI component library
- **Bootstrap** 5.3.5 - CSS framework
- **Google Maps** integration via @angular/google-maps
- **JWT** authentication with jwt-decode
- **Moment.js** for date handling

### Backend
- **Java** with Maven build system
- RESTful API architecture

### Testing & Quality
- **Cypress** 14.2.1 - End-to-end testing
- **Jasmine & Karma** - Unit testing
- **ESLint** - Code linting
- **TypeScript ESLint** - TypeScript-specific linting rules

## Getting Started

### Prerequisites
- Node.js (with npm)
- Java Development Kit (JDK)
- Maven

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm start
   ```
   The application will be available at `http://localhost:4200`

### Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Copy environment configuration:
   ```bash
   cp .env.example .env
   ```

3. Configure your environment variables in the `.env` file

4. Build and run the application:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## Development

### Frontend Development
- **Build for production**: `npm run build`
- **Run tests**: `npm test`
- **Run linting**: `npm run lint`

### Backend Development
- **Run tests**: `mvn test`
- **Check code style**: `mvn checkstyle:check`

### Login
![img_6.png](img/img_6.png)
### Listing of trips
![img.png](img/img.png)
### Interrail example trip
![img_1.png](img/img_1.png)
### Inviting friends to collaborate in real time
![img_3.png](img/img_3.png)
### Adding a transportation from A to B
![img_2.png](img/img_2.png)
### Uploading documents
![img_5.png](img/img_5.png)
### Adding notes to the trip
![img_4.png](img/img_4.png)

