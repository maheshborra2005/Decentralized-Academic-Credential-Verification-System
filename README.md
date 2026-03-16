# Academic Credential Verification System

A decentralized academic credential verification system that leverages blockchain technology to provide secure credential issuance, on-demand verification, and management through a hybrid blockchain-database architecture.

## Project Structure

```
├── backend/                 # Spring Boot backend application
│   ├── src/main/java/      # Java source code
│   ├── src/main/resources/ # Configuration files
│   └── pom.xml            # Maven dependencies
├── frontend/               # React TypeScript frontend
│   ├── src/               # React source code
│   ├── public/            # Static assets
│   └── package.json       # NPM dependencies
└── README.md              # This file
```

## Technology Stack

### Backend
- **Java 17+** with Spring Boot 3.x
- **Spring Security** for authentication and authorization
- **Spring Data JPA** for database operations
- **PostgreSQL** for data storage
- **Web3j** for Ethereum blockchain integration
- **JWT** for token-based authentication
- **BCrypt** for password hashing

### Frontend
- **React 18+** with TypeScript
- **Material-UI** for UI components
- **React Router** for navigation
- **Axios** for API communication

### Blockchain
- **Ethereum** blockchain for immutable credential storage
- **Solidity** smart contracts
- **MetaMask** wallet integration

## Prerequisites

Before running the application, ensure you have the following installed:

1. **Java 17+**
2. **Node.js 16+** and npm
3. **PostgreSQL 14+**
4. **Maven 3.6+**
5. **Git**

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE credential_verification;
CREATE USER credential_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE credential_verification TO credential_user;
```

### 2. Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Update database configuration in `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/credential_verification
       username: credential_user
       password: your_password
   ```

3. Install dependencies and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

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

The frontend will start on `http://localhost:3000`

## Configuration

### Environment Variables

Create a `.env` file in the backend directory with the following variables:

```env
DB_USERNAME=credential_user
DB_PASSWORD=your_password
JWT_SECRET=your_jwt_secret_key
ETHEREUM_NETWORK_URL=http://localhost:8545
CONTRACT_ADDRESS=your_contract_address
PRIVATE_KEY=your_private_key
```

### CORS Configuration

The backend is configured to allow requests from:
- `http://localhost:3000` (React development server)
- `http://localhost:3001` (Alternative frontend port)

## API Endpoints

### Health Check
- `GET /api/health` - System health status

### Authentication (To be implemented)
- `POST /api/auth/student/register` - Student registration
- `POST /api/auth/student/login` - Student login
- `POST /api/auth/operational/register` - Staff registration
- `POST /api/auth/operational/login` - Staff login

### Credentials (To be implemented)
- `POST /api/credentials/issue` - Issue credential
- `GET /api/credentials/student/{id}` - Get student credentials
- `POST /api/credentials/{id}/revoke` - Revoke credential

### Verification (To be implemented)
- `GET /api/verify/credential/{hash}` - Verify credential
- `GET /api/verify/link/{token}` - Verify by share link

## Security Features

- **HTTPS/TLS** encryption for all communications
- **JWT** token-based authentication
- **BCrypt** password hashing with 12 rounds
- **Role-based access control** (RBAC)
- **CORS** configuration for cross-origin requests
- **Multi-factor authentication** for admin users

## Development

### Running Tests

Backend tests:
```bash
cd backend
mvn test
```

Frontend tests:
```bash
cd frontend
npm test
```

### Building for Production

Backend:
```bash
cd backend
mvn clean package
```

Frontend:
```bash
cd frontend
npm run build
```

## Next Steps

This is the initial project setup. The following features will be implemented in subsequent tasks:

1. Database schema and JPA entities
2. Authentication and authorization system
3. Smart contract integration
4. Credential issuance functionality
5. Verification system
6. Student and issuer portals
7. Audit and compliance features

## Contributing

Please refer to the task list in `.kiro/specs/academic-credential-verification/tasks.md` for implementation priorities and requirements.