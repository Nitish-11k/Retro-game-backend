#!/bin/bash

# Test script for signup endpoint
echo "Testing signup endpoint..."

# Start the application in background
mvn spring-boot:run &
APP_PID=$!

# Wait for application to start
echo "Waiting for application to start..."
sleep 10

# Test signup
echo "Testing signup with your provided data..."
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlays",
    "email": "ujjwal.k.s1410@gmail.com",
    "password": "validpw"
  }'

echo -e "\n\nSignup test completed."

# Test signin 
echo "Testing signin..."
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "UjjuPlays", 
    "password": "validpw"
  }'

echo -e "\n\nSignin test completed."

# Stop the application
kill $APP_PID
echo "Application stopped."
