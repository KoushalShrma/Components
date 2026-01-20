# Moqui Training Assignment - MySQL Configuration & Person Service

## Assignment Overview
This assignment demonstrates:
1. MySQL 8.0 configuration with Moqui Framework
2. Custom Person creation service with validation
3. REST API implementation
4. Entity relationships (Party ↔ Person)

---

## Setup Instructions

### Step 1: Fix MySQL XA Transaction Error

The error `XAER_RMERR: Fatal error occurred in the transaction branch` occurs because MySQL 8.0+ requires special privileges for XA transactions.

**Run these commands in MySQL as root:**

```sql
-- Connect to MySQL
mysql -u root -p

-- Grant required privileges to moqui user
GRANT XA_RECOVER_ADMIN ON *.* TO 'moqui'@'localhost';
GRANT PROCESS ON *.* TO 'moqui'@'localhost';
FLUSH PRIVILEGES;

-- Verify grants
SHOW GRANTS FOR 'moqui'@'localhost';
```

### Step 2: Restart MySQL Service

After updating my.ini and granting privileges:

```powershell
# Windows - Run as Administrator
net stop MySQL80
net start MySQL80
```

### Step 3: Run Moqui Load

```powershell
cd K:\Project\moqui-framework
.\gradlew load
```

---

## Files Created

### 1. PartyServices.xml
**Location:** `runtime/component/party/service/party/PartyServices.xml`

**Services defined:**
- `party.PartyServices.create#Person` - Create Person with Party validation
- `party.PartyServices.get#Person` - Get Person details

### 2. PersonServices.groovy
**Location:** `runtime/component/party/service/party/PersonServices.groovy`

**Services defined:**
- `party.PersonServices.createPersonWithValidation` - Advanced validation in Groovy
- `party.PersonServices.getPersonDetails` - Get Person with Party info
- `party.PersonServices.updatePerson` - Update Person record
- `party.PersonServices.listAllPersons` - List all Persons with pagination

### 3. party.rest.xml
**Location:** `runtime/component/party/service/party.rest.xml`

**REST Endpoints:**
| Method | URL | Description |
|--------|-----|-------------|
| GET | /rest/s1/party/persons | List all persons |
| POST | /rest/s1/party/persons | Create new person |
| GET | /rest/s1/party/persons/{partyId} | Get person by ID |
| PUT | /rest/s1/party/persons/{partyId} | Update person |
| POST | /rest/s1/party/parties | Create party |
| GET | /rest/s1/party/parties | List parties |

### 4. PARTY_COMPONENT_EXPLANATION.md
**Location:** `runtime/component/party/PARTY_COMPONENT_EXPLANATION.md`

Complete explanation of all concepts in Hinglish for VP interview preparation.

---

## Testing the Service

### Method 1: Moqui Service Tools UI

1. Start Moqui: `.\gradlew run`
2. Open http://localhost:8080
3. Login (admin/admin)
4. Go to **Tools → Service**
5. Search for `party.PartyServices.create#Person`
6. Enter values:
   - partyId: PARTY001 (must exist in Party table)
   - firstName: Rahul
   - lastName: Sharma
7. Click Execute

### Method 2: REST API with Postman

**Step 1: Create Party first**
```
POST http://localhost:8080/rest/s1/party/parties
Headers:
  Content-Type: application/json
  Authorization: Basic YWRtaW46YWRtaW4=

Body:
{
    "partyId": "PARTY001",
    "partyTypeEnumId": "PtyPerson"
}
```

**Step 2: Create Person**
```
POST http://localhost:8080/rest/s1/party/persons
Headers:
  Content-Type: application/json
  Authorization: Basic YWRtaW46YWRtaW4=

Body:
{
    "partyId": "PARTY001",
    "firstName": "Rahul",
    "lastName": "Sharma",
    "dateOfBirth": "1990-05-15"
}
```

**Step 3: Get Person**
```
GET http://localhost:8080/rest/s1/party/persons/PARTY001
Headers:
  Authorization: Basic YWRtaW46YWRtaW4=
```

---

## Key Concepts Explained

### 1. Why entity_ds_host = 127.0.0.1?
- 127.0.0.1 is the loopback IP address
- It refers to the local machine (localhost)
- Database server is running on the same machine

### 2. Why CHARACTER SET utf8?
- Supports international characters (Hindi, Chinese, etc.)
- Standard for web applications
- utf8mb4 recommended for full Unicode support (emojis)

### 3. What is JDBC Driver?
- Java Database Connectivity driver
- Bridge between Java application and MySQL
- `Class.forName("com.mysql.cj.jdbc.Driver")` loads the driver

### 4. Why XA_RECOVER_ADMIN privilege?
- MySQL 8.0+ requires this for XA transactions
- Moqui uses Bitronix Transaction Manager
- XA enables distributed transactions

### 5. Party vs Person relationship
- Party is the parent entity (base)
- Person is linked to Party via partyId (foreign key)
- One-to-one relationship
- Person cannot exist without Party

---

## Troubleshooting

### Error: XAER_RMERR
**Solution:** Grant XA_RECOVER_ADMIN privilege (see Step 1)

### Error: Access denied for user 'moqui'
**Solution:** Verify password in MoquiDevConf.xml matches MySQL user

### Error: Party not found
**Solution:** Create Party record before creating Person

### Error: Service not found
**Solution:** Restart Moqui server after adding new services

---

## MySQL my.ini Changes

Key additions for Moqui compatibility:
```ini
# Character set for UTF-8 support
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci

# XA transaction support
innodb_support_xa=ON
performance_schema=ON
```

---

## Author
Moqui Training Assignment

## Date
January 2026

