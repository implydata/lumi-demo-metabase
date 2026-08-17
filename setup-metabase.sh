#!/bin/sh
#
# setup-metabase.sh — One-shot init script for Metabase with native Lumi driver.
#
# Waits for Metabase to become ready, then:
#   1. Fetches the setup token and creates the admin user via /api/setup
#   2. Removes default sample database and example dashboard
#   3. Adds the Lumi database connection using the native 'lumi' driver
#   4. Creates saved questions (cards) defaulting to last 24 hours with date filters
#   5. Creates dashboard with Start Date / End Date filter selectors
#
# Runs inside the metabase-init container (curlimages/curl).
#
set -eu

MB="${METABASE_URL:-http://metabase:3000}"
ADMIN_EMAIL="admin@example.com"
ADMIN_PASS="druid123!"

extract_id() {
  echo "$1" | awk -F'"id":' '{for(i=2;i<=NF;i++){split($i,a,"[,}]"); val=a[1]; if(val ~ /^[0-9]+$/ && val != "1") {print val; exit}}}' || echo ""
}

# ---------- Wait for Metabase ----------

echo "Waiting for Metabase to be ready..."
until curl -sf "${MB}/api/health" | grep -q '"status":"ok"'; do
  sleep 5
done
echo "Metabase is ready."

# ---------- 1. Initial Setup — create admin user ----------

echo "Fetching setup token..."
SETUP_TOKEN=""
for i in $(seq 1 30); do
  PROPS=$(curl -sf "${MB}/api/session/properties" 2>/dev/null || echo "{}")
  SETUP_TOKEN=$(echo "$PROPS" | sed -n 's/.*"setup-token":"\([^"]*\)".*/\1/p')
  if [ -n "$SETUP_TOKEN" ]; then
    break
  fi
  if echo "$PROPS" | grep -q '"has-user-setup":true'; then
    echo "Metabase is already set up."
    break
  fi
  sleep 2
done

if [ -n "$SETUP_TOKEN" ]; then
  echo "Running initial setup with token..."
  SETUP_RESP=$(curl -sf -X POST "${MB}/api/setup" \
    -H "Content-Type: application/json" \
    -d "{
      \"token\": \"${SETUP_TOKEN}\",
      \"user\": {
        \"first_name\": \"Lumi\",
        \"last_name\": \"Admin\",
        \"email\": \"${ADMIN_EMAIL}\",
        \"password\": \"${ADMIN_PASS}\",
        \"site_name\": \"Lumi Demo\"
      },
      \"database\": null,
      \"invite\": null,
      \"prefs\": {
        \"site_name\": \"Lumi Demo\",
        \"site_locale\": \"en\",
        \"allow_tracking\": false
      }
    }" 2>/dev/null || echo "SETUP_FAILED")

  if echo "$SETUP_RESP" | grep -q "SETUP_FAILED"; then
    echo "WARNING: Setup call failed. Attempting login instead..."
  else
    echo "Setup completed successfully."
  fi
fi

# ---------- Obtain session token ----------

echo "Logging in..."
SESSION=""
for i in $(seq 1 10); do
  LOGIN_RESP=$(curl -sf -X POST "${MB}/api/session" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"${ADMIN_EMAIL}\",\"password\":\"${ADMIN_PASS}\"}" 2>/dev/null || echo "")
  SESSION=$(echo "$LOGIN_RESP" | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')
  if [ -n "$SESSION" ]; then
    break
  fi
  echo "  Login attempt $i failed, retrying..."
  sleep 5
done

if [ -z "$SESSION" ]; then
  echo "ERROR: Failed to obtain session token after 10 attempts."
  exit 1
fi
echo "Session token obtained."

# ---------- 2. Remove Sample Database & Example Dashboards ----------

echo "Removing sample database and example dashboards..."
curl -sf -X DELETE "${MB}/api/database/1" -H "X-Metabase-Session: ${SESSION}" >/dev/null 2>&1 || true
curl -sf -X DELETE "${MB}/api/dashboard/1" -H "X-Metabase-Session: ${SESSION}" >/dev/null 2>&1 || true

# ---------- 3. Add Lumi Database Connection ----------

echo "Adding Lumi database connection..."
CLEAN_HOST=$(echo "${LUMI_JDBC_API_URL}" | sed -e 's|^https://||' -e 's|^http://||' -e 's|:443$||' -e 's|/$||')

DB_RESP=$(curl -sf -X POST "${MB}/api/database" \
  -H "Content-Type: application/json" \
  -H "X-Metabase-Session: ${SESSION}" \
  -d "{
    \"name\": \"Lumi\",
    \"engine\": \"lumi\",
    \"details\": {
      \"host\": \"${CLEAN_HOST}\",
      \"port\": 443,
      \"api-key-value\": \"${LUMI_JDBC_API_KEY}\",
      \"password\": \"${LUMI_JDBC_API_KEY}\"
    }
  }" 2>/dev/null || echo "{}")
DB_ID=$(extract_id "$DB_RESP")

if [ -z "$DB_ID" ]; then
  echo "Querying existing databases for Lumi..."
  DBS=$(curl -sf "${MB}/api/database" -H "X-Metabase-Session: ${SESSION}" 2>/dev/null || echo "{}")
  DB_ID=$(echo "$DBS" | sed -n 's/.*"id":\([0-9]*\),"is_on_demand":[^}]*"name":"Lumi".*/\1/p')
  if [ -z "$DB_ID" ]; then
    echo "WARNING: Could not parse database ID. Using ID 2."
    DB_ID=2
  fi
fi
echo "Database registered with ID: ${DB_ID}"

# Give Metabase a moment to complete metadata sync
sleep 5

# ---------- 4. Create Saved Questions (Cards) with 24h Default & Date Filters ----------

echo "Creating saved questions with 24-hour default and date filter parameters..."

# Card 1: Requests Over Time
CARD1_RESP=$(curl -sf -X POST "${MB}/api/card" \
  -H "Content-Type: application/json" \
  -H "X-Metabase-Session: ${SESSION}" \
  -d "{
    \"name\": \"Requests Over Time\",
    \"display\": \"line\",
    \"visualization_settings\": {
      \"graph.dimensions\": [\"time\"],
      \"graph.metrics\": [\"Requests\"],
      \"graph.x_axis.title_text\": \"Time\",
      \"graph.y_axis.title_text\": \"Requests\"
    },
    \"dataset_query\": {
      \"database\": ${DB_ID},
      \"type\": \"native\",
      \"native\": {
        \"query\": \"SELECT TIME_FLOOR(__time, 'PT1H') AS \\\"time\\\", COUNT(*) AS \\\"Requests\\\" FROM iow_events WHERE IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'index') = 'labs_demo_web_lumi' AND __time >= COALESCE([[TIMESTAMP {{start_date}},]] CURRENT_TIMESTAMP - INTERVAL '24' HOUR) [[AND __time <= TIMESTAMP {{end_date}}]] GROUP BY 1 ORDER BY 1\",
        \"template-tags\": {
          \"start_date\": {
            \"id\": \"start_date\",
            \"name\": \"start_date\",
            \"display-name\": \"Start Date\",
            \"type\": \"date\"
          },
          \"end_date\": {
            \"id\": \"end_date\",
            \"name\": \"end_date\",
            \"display-name\": \"End Date\",
            \"type\": \"date\"
          }
        }
      }
    }
  }" 2>/dev/null || echo "{}")
CARD1_ID=$(extract_id "$CARD1_RESP")
echo "  Card 1 (Requests Over Time): ID ${CARD1_ID:-unknown}"

# Card 2: Distinct Client IPs by Method
CARD2_RESP=$(curl -sf -X POST "${MB}/api/card" \
  -H "Content-Type: application/json" \
  -H "X-Metabase-Session: ${SESSION}" \
  -d "{
    \"name\": \"Distinct Client IPs by Method\",
    \"display\": \"pie\",
    \"visualization_settings\": {
      \"pie.dimension\": \"Method\",
      \"pie.metric\": \"Distinct Client IPs\"
    },
    \"dataset_query\": {
      \"database\": ${DB_ID},
      \"type\": \"native\",
      \"native\": {
        \"query\": \"SELECT IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'http_method') AS \\\"Method\\\", COUNT(DISTINCT IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'client')) AS \\\"Distinct Client IPs\\\" FROM iow_events WHERE IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'index') = 'labs_demo_web_lumi' AND IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'http_method') IS NOT NULL AND __time >= COALESCE([[TIMESTAMP {{start_date}},]] CURRENT_TIMESTAMP - INTERVAL '24' HOUR) [[AND __time <= TIMESTAMP {{end_date}}]] GROUP BY 1\",
        \"template-tags\": {
          \"start_date\": {
            \"id\": \"start_date\",
            \"name\": \"start_date\",
            \"display-name\": \"Start Date\",
            \"type\": \"date\"
          },
          \"end_date\": {
            \"id\": \"end_date\",
            \"name\": \"end_date\",
            \"display-name\": \"End Date\",
            \"type\": \"date\"
          }
        }
      }
    }
  }" 2>/dev/null || echo "{}")
CARD2_ID=$(extract_id "$CARD2_RESP")
echo "  Card 2 (Distinct Client IPs by Method): ID ${CARD2_ID:-unknown}"

# Card 3: Top Referrers
CARD3_RESP=$(curl -sf -X POST "${MB}/api/card" \
  -H "Content-Type: application/json" \
  -H "X-Metabase-Session: ${SESSION}" \
  -d "{
    \"name\": \"Top Referrers\",
    \"display\": \"row\",
    \"visualization_settings\": {
      \"graph.dimensions\": [\"Referrer\"],
      \"graph.metrics\": [\"Count\"],
      \"graph.x_axis.title_text\": \"Referrer\",
      \"graph.y_axis.title_text\": \"Count\"
    },
    \"dataset_query\": {
      \"database\": ${DB_ID},
      \"type\": \"native\",
      \"native\": {
        \"query\": \"SELECT IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'http_referrer') AS \\\"Referrer\\\", COUNT(*) AS \\\"Count\\\" FROM iow_events WHERE IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'index') = 'labs_demo_web_lumi' AND IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'http_referrer') IS NOT NULL AND IOW_LOG_FIELD_KEY_VALUE(\\\"_log\\\", 'http_referrer') <> '-' AND __time >= COALESCE([[TIMESTAMP {{start_date}},]] CURRENT_TIMESTAMP - INTERVAL '24' HOUR) [[AND __time <= TIMESTAMP {{end_date}}]] GROUP BY 1 ORDER BY 2 DESC LIMIT 10\",
        \"template-tags\": {
          \"start_date\": {
            \"id\": \"start_date\",
            \"name\": \"start_date\",
            \"display-name\": \"Start Date\",
            \"type\": \"date\"
          },
          \"end_date\": {
            \"id\": \"end_date\",
            \"name\": \"end_date\",
            \"display-name\": \"End Date\",
            \"type\": \"date\"
          }
        }
      }
    }
  }" 2>/dev/null || echo "{}")
CARD3_ID=$(extract_id "$CARD3_RESP")
echo "  Card 3 (Top Referrers): ID ${CARD3_ID:-unknown}"

# ---------- 5. Create Dashboard with Date Filter Parameters ----------

echo "Creating dashboard with date filters..."
DASH_RESP=$(curl -sf -X POST "${MB}/api/dashboard" \
  -H "Content-Type: application/json" \
  -H "X-Metabase-Session: ${SESSION}" \
  -d '{
    "name": "Lumi Overview",
    "parameters": [
      {
        "id": "param_start_date",
        "name": "Start Date",
        "slug": "start_date",
        "type": "date/single",
        "sectionId": "date"
      },
      {
        "id": "param_end_date",
        "name": "End Date",
        "slug": "end_date",
        "type": "date/single",
        "sectionId": "date"
      }
    ]
  }' 2>/dev/null || echo "{}")
DASH_ID=$(extract_id "$DASH_RESP")

if [ -n "$DASH_ID" ]; then
  echo "Dashboard created with ID: ${DASH_ID}"
  echo "Adding cards to dashboard and mapping date parameters..."
  DASHCARDS=""
  [ -n "${CARD1_ID}" ] && DASHCARDS="{\"id\": -1, \"card_id\": ${CARD1_ID}, \"row\": 0, \"col\": 0, \"size_x\": 18, \"size_y\": 8, \"parameter_mappings\": [{\"parameter_id\": \"param_start_date\", \"card_id\": ${CARD1_ID}, \"target\": [\"variable\", [\"template-tag\", \"start_date\"]]}, {\"parameter_id\": \"param_end_date\", \"card_id\": ${CARD1_ID}, \"target\": [\"variable\", [\"template-tag\", \"end_date\"]]}]}"
  [ -n "${CARD2_ID}" ] && DASHCARDS="${DASHCARDS:+${DASHCARDS}, }{\"id\": -2, \"card_id\": ${CARD2_ID}, \"row\": 8, \"col\": 0, \"size_x\": 9, \"size_y\": 8, \"parameter_mappings\": [{\"parameter_id\": \"param_start_date\", \"card_id\": ${CARD2_ID}, \"target\": [\"variable\", [\"template-tag\", \"start_date\"]]}, {\"parameter_id\": \"param_end_date\", \"card_id\": ${CARD2_ID}, \"target\": [\"variable\", [\"template-tag\", \"end_date\"]]}]}"
  [ -n "${CARD3_ID}" ] && DASHCARDS="${DASHCARDS:+${DASHCARDS}, }{\"id\": -3, \"card_id\": ${CARD3_ID}, \"row\": 8, \"col\": 9, \"size_x\": 9, \"size_y\": 8, \"parameter_mappings\": [{\"parameter_id\": \"param_start_date\", \"card_id\": ${CARD3_ID}, \"target\": [\"variable\", [\"template-tag\", \"start_date\"]]}, {\"parameter_id\": \"param_end_date\", \"card_id\": ${CARD3_ID}, \"target\": [\"variable\", [\"template-tag\", \"end_date\"]]}]}"
  
  if [ -n "${DASHCARDS}" ]; then
    curl -sf -X PUT "${MB}/api/dashboard/${DASH_ID}" \
      -H "Content-Type: application/json" \
      -H "X-Metabase-Session: ${SESSION}" \
      -d "{
        \"parameters\": [
          {
            \"id\": \"param_start_date\",
            \"name\": \"Start Date\",
            \"slug\": \"start_date\",
            \"type\": \"date/single\",
            \"sectionId\": \"date\"
          },
          {
            \"id\": \"param_end_date\",
            \"name\": \"End Date\",
            \"slug\": \"end_date\",
            \"type\": \"date/single\",
            \"sectionId\": \"date\"
          }
        ],
        \"dashcards\": [${DASHCARDS}]
      }" > /dev/null 2>&1
    echo "Cards added and mapped to date filter parameters."
  fi
fi

echo ""
echo "========================================"
echo "  Metabase setup complete!"
echo "  Dashboard: http://localhost:3001/dashboard/${DASH_ID:-2}"
echo "  Login:     ${ADMIN_EMAIL} / ${ADMIN_PASS}"
echo "========================================"
