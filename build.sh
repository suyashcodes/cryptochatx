#!/bin/bash

# Cryptochat X: StegoMessenger Build Script
# This script compiles and packages the Java application

set -e  # Exit on any error

echo "🔐💬 Building Cryptochat X: StegoMessenger..."
echo "================================================"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher and try again"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "❌ Error: Java 11 or higher is required"
    echo "Current Java version: $(java -version 2>&1 | head -n1)"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Error: Maven is not installed or not in PATH"
    echo "Please install Apache Maven and try again"
    exit 1
fi

echo "✅ Java version: $(java -version 2>&1 | head -n1)"
echo "✅ Maven version: $(mvn -version | head -n1)"
echo ""

# Create necessary directories
echo "📁 Creating directories..."
mkdir -p src/main/resources
mkdir -p target/classes
mkdir -p logs

# Check if config.properties exists
if [ ! -f "src/main/resources/config.properties" ]; then
    echo "⚠️  Warning: config.properties not found"
    echo "Creating template config file..."
    cat > src/main/resources/config.properties << EOF
# Supabase Configuration
supabase.url=YOUR_SUPABASE_URL
supabase.key=YOUR_SUPABASE_ANON_KEY

# Server Configuration
server.port=8080
server.max.connections=50

# Security Configuration
encryption.default.method=AES-256
key.expiry.hours=24

# Logging Configuration
logging.level=INFO
logging.file=logs/cryptochat.log
EOF
    echo "📝 Please edit src/main/resources/config.properties with your Supabase credentials"
fi

# Clean previous build
echo "🧹 Cleaning previous build..."
mvn clean -q

# Compile the project
echo "🔨 Compiling Java sources..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi

# Run tests (if any)
echo "🧪 Running tests..."
mvn test -q

# Package the application
echo "📦 Packaging application..."
mvn package -q

if [ $? -ne 0 ]; then
    echo "❌ Packaging failed!"
    exit 1
fi

# Create executable JAR with dependencies
echo "🎯 Creating executable JAR..."
mvn package shade:shade -q

# Make the JAR executable (if on Unix-like system)
if [ -f "target/steganography-messenger-1.0.0.jar" ]; then
    chmod +x target/steganography-messenger-1.0.0.jar
fi

echo ""
echo "✅ Build completed successfully!"
echo ""
echo "📋 Build Summary:"
echo "=================="
echo "• Main JAR: target/steganography-messenger-1.0.0.jar"
echo "• Classes: target/classes/"
echo "• Dependencies: Included in JAR"
echo ""
echo "🚀 Usage:"
echo "========="
echo "# Start server:"
echo "java -jar target/steganography-messenger-1.0.0.jar server"
echo ""
echo "# Start client:"
echo "java -jar target/steganography-messenger-1.0.0.jar client"
echo ""
echo "# Or use the class files directly:"
echo "java -cp target/classes com.cryptochat.CryptochatApplication server"
echo "java -cp target/classes com.cryptochat.CryptochatApplication client"
echo ""
echo "📝 Next Steps:"
echo "=============="
echo "1. Configure Supabase credentials in src/main/resources/config.properties"
echo "2. Run the database schema from database/schema.sql in your Supabase project"
echo "3. Start the server and client applications"
echo ""
echo "🔐 Security Notes:"
echo "=================="
echo "• Always use HTTPS in production"
echo "• Keep your Supabase credentials secure"
echo "• Use strong encryption keys"
echo "• Regularly update dependencies"
echo ""
echo "Happy secure chatting! 🎉"