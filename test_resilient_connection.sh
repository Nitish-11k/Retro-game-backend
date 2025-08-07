#!/bin/bash

echo "🛡️  Testing Resilient Database Connection & Location-Aware Authentication..."

# Start the application in background
echo "🚀 Starting application..."
mvn spring-boot:run > app.log 2>&1 &
APP_PID=$!

# Wait for application to start
echo "⏳ Waiting for application to start..."
sleep 20

echo "💚 Testing application health..."
curl -s -X GET http://localhost:8080/api/health | jq '.'
echo ""

echo "🗄️  Testing database health..."
curl -s -X GET http://localhost:8080/api/health/database | jq '.'
echo ""

echo "🔧 Running manual database connection test..."
curl -s -X POST http://localhost:8080/api/health/database/test | jq '.'
echo ""

echo "📍 Testing location detection..."
curl -s -X GET http://localhost:8080/api/location/current | jq '.'
echo ""

echo "👤 Testing resilient signup with automatic location detection..."
SIGNUP_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlaysResilient",
    "email": "ujjwal.resilient@gmail.com",
    "password": "validpw"
  }')

echo "Signup Response:"
echo "$SIGNUP_RESPONSE" | jq '.'
echo ""

echo "🔐 Testing signin with location information..."
SIGNIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlaysResilient", 
    "password": "validpw"
  }')

echo "Signin Response:"
echo "$SIGNIN_RESPONSE" | jq '.'
echo ""

echo "🗄️  Final database health check..."
curl -s -X GET http://localhost:8080/api/health/database | jq '.'
echo ""

# Stop the application
kill $APP_PID
echo "✅ Tests completed! Application stopped."

echo ""
echo "🎯 Connection Resilience Features Implemented:"
echo "   ✅ Optimized HikariCP connection pool (max 5 connections)"
echo "   ✅ Connection timeout & validation settings"
echo "   ✅ PostgreSQL-specific optimizations"
echo "   ✅ Automatic retry mechanism for database operations"
echo "   ✅ Exponential backoff retry strategy"
echo "   ✅ Graceful degradation with recovery methods"
echo "   ✅ Database health monitoring & alerts"
echo "   ✅ Connection leak detection"
echo "   ✅ Scheduled health checks every 5 minutes"
echo "   ✅ Manual connection testing endpoint"
echo ""
echo "🚨 This should significantly reduce 'max fatal connection' errors!"
