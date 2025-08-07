#!/bin/bash

echo "🎉 TESTING FIXED APPLICATION"
echo "============================="

# Test signup
echo "1. Testing SIGNUP..."
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username": "FixedUser", "email": "fixed@example.com", "password": "validpw"}'
echo -e "\n"

# Test signin
echo "2. Testing SIGNIN..."
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"username": "FixedUser", "password": "validpw"}'
echo -e "\n"

echo "3. Testing health..."
curl -X GET http://localhost:8080/api/health
echo -e "\n"

echo "✅ Tests completed!"
