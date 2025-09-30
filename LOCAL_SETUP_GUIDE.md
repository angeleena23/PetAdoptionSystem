# Pet Adoption System - Local Setup Guide

This guide will walk you through setting up and running the Pet Adoption System on your local computer.

## Step 1: Download This Project from Replit

### Option A: Download as ZIP (Easiest)
1. In the **Files panel** (left sidebar in Replit), click the **3-dot menu (⋮)**
2. Select **"Download as zip"**
3. Save the file to your computer (e.g., Downloads folder)
4. Extract the ZIP file to a folder of your choice (e.g., `C:\Projects\pet-adoption` on Windows or `~/Projects/pet-adoption` on Mac/Linux)

### Option B: Export to GitHub (Recommended)
1. In Replit, click the **"Version Control"** tab (branch icon) on the left
2. Connect your GitHub account if prompted
3. Click **"Publish to GitHub"**
4. Name your repository (e.g., "pet-adoption-system")
5. On your local computer, open Terminal/Command Prompt and run:
   ```bash
   git clone https://github.com/yourusername/pet-adoption-system.git
   cd pet-adoption-system
   ```

---

## Step 2: Install Java JDK 11 or Higher

### Windows:
1. Download **Amazon Corretto 11** (free): https://corretto.aws/downloads/latest/amazon-corretto-11-x64-windows-jdk.msi
2. Run the installer and follow the prompts
3. **Set Environment Variables**:
   - Press `Win + R`, type `sysdm.cpl`, press Enter
   - Go to "Advanced" tab → "Environment Variables"
   - Click "New" under System Variables:
     - Variable Name: `JAVA_HOME`
     - Variable Value: `C:\Program Files\Amazon Corretto\jdk11.x.x` (check actual path)
   - Find "Path" → Click "Edit" → Click "New" → Add `%JAVA_HOME%\bin`
4. **Verify**: Open new Command Prompt and run:
   ```cmd
   java -version
   ```

### macOS:
1. **Using Homebrew** (recommended):
   ```bash
   # Install Homebrew if you don't have it
   /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
   
   # Install Java 11
   brew install --cask temurin11
   ```

2. **Or download manually**: https://corretto.aws/downloads/latest/amazon-corretto-11-aarch64-macos-jdk.pkg

3. **Verify**:
   ```bash
   java -version
   ```

### Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install openjdk-11-jdk
java -version
```

### Linux (Fedora/RHEL):
```bash
sudo yum install java-11-openjdk-devel
java -version
```

---

## Step 3: Install Apache Maven

### Windows:
1. **Download Maven**: https://downloads.apache.org/maven/maven-3/3.9.11/binaries/apache-maven-3.9.11-bin.zip
2. **Extract** to `C:\Program Files\Maven\apache-maven-3.9.11`
3. **Set Environment Variables**:
   - Press `Win + R`, type `sysdm.cpl`, press Enter
   - Go to "Advanced" tab → "Environment Variables"
   - Click "New" under System Variables:
     - Variable Name: `MAVEN_HOME`
     - Variable Value: `C:\Program Files\Maven\apache-maven-3.9.11`
   - Find "Path" → Click "Edit" → Click "New" → Add `%MAVEN_HOME%\bin`
4. **Verify**: Open new Command Prompt:
   ```cmd
   mvn -version
   ```

### macOS:
```bash
# Download
cd /tmp
curl -O https://downloads.apache.org/maven/maven-3/3.9.11/binaries/apache-maven-3.9.11-bin.tar.gz

# Extract and move
tar -xzf apache-maven-3.9.11-bin.tar.gz
sudo mv apache-maven-3.9.11 /opt/apache-maven

# Add to PATH (for zsh - default on macOS)
echo 'export M2_HOME=/opt/apache-maven' >> ~/.zshrc
echo 'export PATH=$M2_HOME/bin:$PATH' >> ~/.zshrc
source ~/.zshrc

# Verify
mvn -version
```

### Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install maven
mvn -version
```

---

## Step 4: Install PostgreSQL

### Windows:
1. **Download PostgreSQL 18**: https://www.enterprisedb.com/downloads/postgres-postgresql-downloads
2. **Run the installer** (requires administrator privileges)
3. **Installation steps**:
   - Choose installation directory (default is fine)
   - Select all components (Server, pgAdmin 4, Command Line Tools, Stack Builder)
   - Choose data directory (default is fine)
   - **Set password for postgres user** - REMEMBER THIS PASSWORD!
   - Port: `5432` (default)
   - Locale: Default
4. **Verify**: Open Command Prompt:
   ```cmd
   psql --version
   ```

### macOS:
**Option 1: Postgres.app** (Easiest)
1. Download from https://postgresapp.com/
2. Move to Applications folder
3. Double-click to open
4. Click "Initialize" to start PostgreSQL

**Option 2: Homebrew**
```bash
brew install postgresql@18
brew services start postgresql@18
```

### Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo service postgresql start
```

---

## Step 5: Set Up the Database

### Create the Database and User:

**Windows:**
```cmd
# Open Command Prompt as Administrator
psql -U postgres

# You'll be prompted for the postgres password you set during installation
```

**macOS/Linux:**
```bash
# Switch to postgres user
sudo -u postgres psql
```

**Then run these SQL commands** (in the psql prompt):

```sql
-- Create database
CREATE DATABASE petadoption;

-- Create user (replace 'yourpassword' with a password of your choice)
CREATE USER petuser WITH PASSWORD 'yourpassword';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE petadoption TO petuser;

-- Connect to the database
\c petadoption

-- Grant schema privileges
GRANT ALL ON SCHEMA public TO petuser;

-- Exit
\q
```

### Create the Tables and Load Sample Data:

Navigate to your project folder and run:

**Windows:**
```cmd
cd C:\Projects\pet-adoption
psql -U petuser -d petadoption -h localhost
```

**macOS/Linux:**
```bash
cd ~/Projects/pet-adoption
psql -U petuser -d petadoption -h localhost
```

**Copy and paste this SQL** (creates tables and sample data):

```sql
-- Create users table
CREATE TABLE users (
    user_id VARCHAR(10) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    name VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    state VARCHAR(50),
    country VARCHAR(50),
    preferred_pet VARCHAR(50)
);

-- Create pets table
CREATE TABLE pets (
    pet_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    species VARCHAR(50) NOT NULL,
    breed VARCHAR(100),
    age INTEGER,
    gender VARCHAR(10),
    size VARCHAR(20),
    color VARCHAR(50),
    vaccination_status VARCHAR(50),
    description TEXT,
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    donator_id VARCHAR(10),
    image_path VARCHAR(255)
);

-- Create adoption_requests table
CREATE TABLE adoption_requests (
    request_id SERIAL PRIMARY KEY,
    pet_id INTEGER REFERENCES pets(pet_id),
    adopter_id VARCHAR(10),
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'PENDING',
    notes TEXT
);

-- Insert sample users
INSERT INTO users VALUES 
('ST001', 'staff', 'STAFF', 'Admin User', '555-0100', 'admin@petadoption.com', 'California', 'USA', 'Dog'),
('AD001', 'pass123', 'ADOPTER', 'John Smith', '555-0101', 'john@email.com', 'California', 'USA', 'Dog'),
('AD002', 'pass123', 'ADOPTER', 'Sarah Johnson', '555-0102', 'sarah@email.com', 'Texas', 'USA', 'Cat'),
('AD003', 'pass123', 'ADOPTER', 'Mike Davis', '555-0103', 'mike@email.com', 'New York', 'USA', 'Rabbit'),
('DO001', 'pass123', 'DONATOR', 'Emily Wilson', '555-0104', 'emily@email.com', 'Florida', 'USA', 'Dog'),
('DO002', 'pass123', 'DONATOR', 'David Brown', '555-0105', 'david@email.com', 'Washington', 'USA', 'Love Birds');

-- Insert sample pets
INSERT INTO pets (name, species, breed, age, gender, size, color, vaccination_status, description, status, donator_id, image_path) VALUES
('Buddy', 'Dog', 'Labrador Retriever', 3, 'Male', 'Large', 'Golden', 'Fully Vaccinated', 'Friendly and energetic Labrador, great with kids!', 'AVAILABLE', 'DO001', 'attached_assets/stock_images/labrador.jpg'),
('Bella', 'Cat', 'Persian', 2, 'Female', 'Medium', 'White', 'Fully Vaccinated', 'Beautiful Persian cat, loves cuddles and quiet environments.', 'AVAILABLE', 'DO001', 'attached_assets/stock_images/persian_cat.jpg'),
('Max', 'Dog', 'Doberman', 4, 'Male', 'Large', 'Black', 'Fully Vaccinated', 'Well-trained Doberman, excellent guard dog and loyal companion.', 'AVAILABLE', 'DO002', 'attached_assets/stock_images/doberman.jpg'),
('Snowball', 'Rabbit', 'Holland Lop', 1, 'Female', 'Small', 'White', 'Vaccinated', 'Adorable fluffy rabbit, perfect for families with children.', 'AVAILABLE', 'DO002', 'attached_assets/stock_images/rabbit.jpg'),
('Romeo & Juliet', 'Love Birds', 'Lovebird Pair', 2, 'Pair', 'Small', 'Multi-colored', 'Healthy', 'Bonded pair of lovebirds, very affectionate and social.', 'AVAILABLE', 'DO001', 'attached_assets/stock_images/lovebirds.jpg');

-- Exit
\q
```

---

## Step 6: Configure Database Connection

Open the file: `src/com/petadoption/database/DatabaseConnection.java`

Update the `getConnection()` method if needed. The default configuration uses environment variable, but you can hardcode for local testing:

```java
private static Connection getConnection() throws SQLException {
    // Option 1: Use environment variable (current setup)
    String url = System.getenv("DATABASE_URL");
    
    // Option 2: Hardcode for local testing (uncomment this if you prefer)
    // String url = "jdbc:postgresql://localhost:5432/petadoption?user=petuser&password=yourpassword";
    
    return DriverManager.getConnection(url);
}
```

**If using Option 2**: Replace `yourpassword` with the password you set for `petuser` in Step 5.

**If using Option 1** (environment variable): Set it before running:

**Windows (Command Prompt):**
```cmd
set DATABASE_URL=jdbc:postgresql://localhost:5432/petadoption?user=petuser&password=yourpassword
```

**Windows (PowerShell):**
```powershell
$env:DATABASE_URL="jdbc:postgresql://localhost:5432/petadoption?user=petuser&password=yourpassword"
```

**macOS/Linux:**
```bash
export DATABASE_URL="jdbc:postgresql://localhost:5432/petadoption?user=petuser&password=yourpassword"
```

---

## Step 7: Run the Application

Open Terminal/Command Prompt, navigate to your project folder, and run:

**All Platforms:**
```bash
# Navigate to project folder
cd /path/to/pet-adoption-system

# Clean and compile
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass=com.petadoption.Main
```

The Pet Adoption System window should appear!

---

## Login Credentials

**Staff Account:**
- Username: `ST001`
- Password: `staff`

**Adopter Accounts:**
- Username: `AD001`, `AD002`, or `AD003`
- Password: `pass123`

**Donator Accounts:**
- Username: `DO001` or `DO002`
- Password: `pass123`

---

## Troubleshooting

### "No suitable driver found"
Make sure the PostgreSQL JDBC driver is in your `pom.xml`. It should have:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.2</version>
</dependency>
```

### "Connection refused"
1. Make sure PostgreSQL is running
2. Check if port 5432 is correct
3. Verify username and password in DATABASE_URL

### "mvn command not found"
Maven is not in your PATH. Go back to Step 3 and verify environment variables.

### "java command not found"
Java is not in your PATH. Go back to Step 2 and verify environment variables.

### Application window doesn't appear
- Check the terminal for error messages
- Verify all database tables were created successfully
- Make sure you're using Java 11 or higher (`java -version`)

---

## Need Help?

If you encounter any issues:
1. Check the terminal output for error messages
2. Verify all steps were completed
3. Make sure PostgreSQL service is running
4. Double-check your database credentials

**Good luck with your presentation!** 🎓
