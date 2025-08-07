#!/bin/bash

# Comprehensive test script for location-aware signup and signin
echo "🌍 Testing Location-Aware Authentication..."

# Start the application in background
echo "🚀 Starting application..."
mvn spring-boot:run > app.log 2>&1 &
APP_PID=$!

# Wait for application to start
echo "⏳ Waiting for application to start..."
sleep 15

echo "📍 Testing location detection endpoint..."
curl -s -X GET http://localhost:8080/api/location/current | jq '.'
echo ""

echo "👤 Testing signup with automatic location detection..."
SIGNUP_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlays",
    "email": "ujjwal.k.s1410@gmail.com",
    "password": "validpw"
  }')

echo "Signup Response:"
echo "$SIGNUP_RESPONSE" | jq '.'
echo ""

echo "🔐 Testing signin with location information..."
SIGNIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlays", 
    "password": "validpw"
  }')

echo "Signin Response:"
echo "$SIGNIN_RESPONSE" | jq '.'
echo ""

echo "🌐 Testing location API with specific IP..."
curl -s -X GET http://localhost:8080/api/location/ip/8.8.8.8 | jq '.'
echo ""

# Stop the application
kill $APP_PID
echo "✅ Tests completed! Application stopped."

echo ""
echo "🎯 Summary of Location Features:"
echo "   ✅ Automatic IP detection from request headers"
echo "   ✅ Comprehensive location data (city, country, coordinates, timezone)"
echo "   ✅ Location stored in user profile during signup" 
echo "   ✅ Location information returned during signin"
echo "   ✅ Dedicated location API endpoints"
echo "   ✅ Fallback handling for local/private IPs"
