# Pet Adoption Centre

## Overview

This is a Pet Adoption Centre management system built with Java Swing for the frontend and JDBC with MySQL for the backend. The application facilitates pet adoption by connecting three types of users: Staff (admins), Adopters (people looking to adopt pets), and Donators (people donating pets for adoption). The system manages user authentication, pet listings, and adoption requests through a role-based access control system.

## User Preferences

Preferred communication style: Simple, everyday language.

## System Architecture

### Frontend Architecture

**Technology**: Java Swing

**Design Pattern**: The application follows a desktop GUI pattern with distinct panels/windows for different user roles and functionalities.

**Key Components**:
- Login/Sign Up Window: Entry point for all users with authentication and registration capabilities
- Role-specific dashboards for Staff, Adopters, and Donators
- Form-based interfaces for data collection during sign up

**Rationale**: Java Swing was chosen to create a traditional desktop application with native look-and-feel, suitable for internal staff use and users who prefer desktop applications over web interfaces.

### Backend Architecture

**Technology**: JDBC (Java Database Connectivity) with direct database access

**Design Pattern**: The backend uses a traditional data access layer pattern where JDBC handles direct SQL queries to MySQL.

**Key Architectural Decisions**:

1. **Database Access**: Direct JDBC connection for database operations
   - **Problem**: Need reliable data persistence and querying capabilities
   - **Solution**: JDBC provides direct SQL execution and result set handling
   - **Pros**: Full control over SQL queries, lightweight, no ORM overhead
   - **Cons**: Manual SQL management, more boilerplate code, SQL injection risks if not properly handled

2. **User Authentication System**: Role-based prefix identification
   - **Problem**: Need to distinguish between three user types
   - **Solution**: Username format with prefixes (ST for Staff, DO for Donator, AD for Adopter)
   - **Rationale**: Simple, human-readable identification that makes user roles immediately apparent
   - **Pros**: Easy to implement, clear role identification, no additional role tables needed
   - **Cons**: Username format is rigid, potential scalability issues with sequential numbering

3. **Data Model** (Anticipated):
   - Users table with columns: user_id (username), password, name, phone, email, state, country, preferred_pet, user_type
   - Pets table for managing pet inventory
   - Adoption/Donation requests table for tracking transactions
   - Staff have full CRUD access to all tables as administrators

### Authentication and Authorization

**Mechanism**: Prefix-based role identification combined with password authentication

**Initial Setup**: Default admin account (ST001/staff) with full privileges

**Authorization Levels**:
- **Staff (ST prefix)**: Full administrative access to all users, pets, and requests
- **Donators (DO prefix)**: Can donate pets to the system
- **Adopters (AD prefix)**: Can browse and request pet adoptions

**Rationale**: Simple role-based access control that ties permissions directly to username format, making role verification straightforward during authentication.

### Data Storage

**Database**: MySQL

**Connection Management**: JDBC drivers for MySQL connectivity

**Key Design Decisions**:
1. Relational database chosen for structured data with clear relationships between users, pets, and requests
2. MySQL selected for reliability, widespread adoption, and compatibility with JDBC
3. Expected schema includes proper foreign key relationships between users and their associated pets/requests

## External Dependencies

### Database
- **MySQL**: Primary data storage for users, pets, and adoption/donation requests
- **MySQL JDBC Driver (mysql-connector-java)**: Required for Java-to-MySQL connectivity

### Java Libraries
- **Java Swing**: Built-in Java GUI toolkit (part of Java SE, no external dependency)
- **JDBC API**: Built-in Java database connectivity API (part of Java SE)

### No Third-Party Services
The application appears to be a standalone system without external API integrations, payment gateways, or cloud services. All functionality is self-contained within the Java application and MySQL database.