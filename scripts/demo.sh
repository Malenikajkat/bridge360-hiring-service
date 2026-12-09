#!/bin/bash

set -e

BASE_URL="http://localhost:8080"

echo "=== Bridge360 Hiring Service Demo ==="
echo ""

# Start the server in background
echo "Starting server..."
mvn clean package -DskipTests -q > /dev/null 2>&1
java -jar target/*-shaded.jar &
SERVER_PID=$!
sleep 5

# Helper function
wait_for_server() {
    echo "Waiting for server to be ready..."
    for i in {1..30}; do
        if curl -s "$BASE_URL/health" > /dev/null 2>&1; then
            echo "Server is ready!"
            return 0
        fi
        sleep 1
    done
    echo "Error: Server did not start in time"
    kill $SERVER_PID 2>/dev/null || true
    exit 1
}

wait_for_server

echo ""
echo "--- 1. Health Check ---"
curl -s "$BASE_URL/health" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/health"
echo ""

echo "--- 2. Create Company ---"
COMPANY_RESPONSE=$(curl -s -X POST "$BASE_URL/api/companies" \
  -H "Content-Type: application/json" \
  -d '{"name":"TechCorp","email":"hr@techcorp.com","industry":"Technology"}')
echo "Response: $COMPANY_RESPONSE"
COMPANY_ID=$(echo "$COMPANY_RESPONSE" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])" 2>/dev/null || echo "1")
echo ""

echo "--- 3. Create Candidate ---"
CANDIDATE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/candidates" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@example.com","phone":"+1234567890","currentTitle":"Senior Developer","currentSalary":120000,"expectedSalary":150000,"location":"New York","skills":"Java, Spring Boot, React","experienceYears":5,"resumeUrl":"https://example.com/resume.pdf"}')
echo "Response: $CANDIDATE_RESPONSE"
CANDIDATE_ID=$(echo "$CANDIDATE_RESPONSE" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])" 2>/dev/null || echo "1")
echo ""

echo "--- 4. Create Job ---"
JOB_RESPONSE=$(curl -s -X POST "$BASE_URL/api/jobs" \
  -H "Content-Type: application/json" \
  -d "{\"companyId\":\"$COMPANY_ID\",\"title\":\"Full Stack Developer\",\"description\":\"We are looking for a Full Stack Developer\",\"minSalary\":130000,\"maxSalary\":160000,\"location\":\"New York\",\"status\":\"OPEN\",\"skillsRequired\":[\"Java\",\"Spring Boot\",\"React\"]}")
echo "Response: $JOB_RESPONSE"
JOB_ID=$(echo "$JOB_RESPONSE" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])" 2>/dev/null || echo "1")
echo ""

echo "--- 5. Apply for Job ---"
curl -s -X POST "$BASE_URL/api/jobs/$JOB_ID/applications" \
  -H "Content-Type: application/json" \
  -d "{\"candidateId\":\"$CANDIDATE_ID\",\"coverLetter\":\"I am very interested in this position.\"}"
echo ""

echo "--- 6. Get Job Applications ---"
curl -s "$BASE_URL/api/jobs/$JOB_ID/applications" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/jobs/$JOB_ID/applications"
echo ""

echo "--- 7. Update Application Status ---"
APPLICATION_ID=$(curl -s "$BASE_URL/api/jobs/$JOB_ID/applications" | python3 -c "import sys,json; data=json.load(sys.stdin); print(data[0]['id'])" 2>/dev/null || echo "1")
curl -s -X PUT "$BASE_URL/api/applications/$APPLICATION_ID/status" \
  -H "Content-Type: application/json" \
  -d '{"status":"SHORTLISTED"}'
echo ""

echo "--- 8. Search Candidates ---"
curl -s "$BASE_URL/api/candidates/search?skill=Java&experienceYears=5" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/candidates/search?skill=Java&experienceYears=5"
echo ""

echo "--- 9. Get All Companies ---"
curl -s "$BASE_URL/api/companies" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/companies"
echo ""

echo "--- 10. Get All Jobs ---"
curl -s "$BASE_URL/api/jobs" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/jobs"
echo ""

# Cleanup
echo ""
echo "Stopping server..."
kill $SERVER_PID 2>/dev/null || true
echo "Demo completed!"
