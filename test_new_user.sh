#!/bin/bash

echo "🧪 TESTING WITH NEW USER"
echo "========================="

# Test with a unique username to avoid conflicts
TIMESTAMP=$(date +%s)
USERNAME="testuser$TIMESTAMP"

echo "1. Testing SIGNUP with user: $USERNAME"
SIGNUP_RESULT=$(curl -s -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d "{\"username\": \"$USERNAME\", \"email\": \"$USERNAME@example.com\", \"password\": \"test123\"}")

echo "$SIGNUP_RESULT"

echo -e "\n2. Testing SIGNIN with user: $USERNAME"
SIGNIN_RESULT=$(curl -s -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d "{\"username\": \"$USERNAME\", \"password\": \"test123\"}")

echo "$SIGNIN_RESULT"

echo -e "\n✅ Tests completed!"
