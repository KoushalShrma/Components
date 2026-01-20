# Moqui Framework - VP Interview Q&A & Troubleshooting Guide
# Complete Preparation Document for Evaluation

===============================================================================================
## SECTION 1: MYSQL CONFIGURATION QUESTIONS
===============================================================================================

### Q1: What is MySQL and why are we using it with Moqui?

**Answer:**
MySQL ek open-source Relational Database Management System (RDBMS) hai.
- Moqui ko data store karne ke liye database chahiye
- MySQL free hai aur widely used hai
- Enterprise-ready hai with good performance
- JDBC driver available hai Java ke liye

**English:** MySQL is an open-source database. Moqui needs a database to store application data. MySQL is free, widely used, and has good Java support through JDBC.

---

### Q2: What is the purpose of `mysql_secure_installation`?

**Answer:**
Yeh command MySQL installation ko secure karta hai:
1. **Root password set karna** - Default mein password nahi hota
2. **Anonymous users remove karna** - Security risk hai
3. **Remote root login disable karna** - Hackers se bachav
4. **Test database remove karna** - Unnecessary hai production mein
5. **Privilege tables reload karna** - Changes apply karna

**Command:**
```bash
mysql_secure_installation
```

---

### Q3: What is CHARACTER SET utf8 and why is it used?

**Answer:**
- **UTF-8**: Unicode Transformation Format - 8 bit encoding
- **Purpose**: International characters support (Hindi, Chinese, Arabic, Emojis)
- **Impact**: 
  - Data properly store hota hai
  - No character corruption
  - Web standard hai

**Types:**
- `utf8`: 3 bytes per character (limited Unicode)
- `utf8mb4`: 4 bytes per character (full Unicode - recommended)
- `latin1`: Western European characters only
- `ascii`: English characters only

**SQL Command:**
```sql
CREATE DATABASE moqui CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

### Q4: What is JDBC Driver? Explain Class.forName("com.mysql.cj.jdbc.Driver")

**Answer:**
- **JDBC**: Java Database Connectivity - Java ka API for database access
- **Driver**: Software jo Java aur Database ke beech communication karta hai

**Class.forName() explanation:**
```java
Class.forName("com.mysql.cj.jdbc.Driver");
```
- Yeh line driver class ko JVM memory mein load karta hai
- "com.mysql.cj.jdbc.Driver" - MySQL driver ka fully qualified class name
- Driver register ho jata hai DriverManager ke saath
- Iske baad connections create ho sakte hain

**Modern Java (JDBC 4.0+):**
- Auto-loading hoti hai - Class.forName() optional hai
- ServiceLoader mechanism use hota hai

---

### Q5: What is 127.0.0.1? Difference between 127.0.0.1 and localhost?

**Answer:**

| Aspect | 127.0.0.1 | localhost |
|--------|-----------|-----------|
| Type | IP Address | Hostname |
| Protocol | Always TCP/IP | Can be socket or TCP/IP |
| Resolution | Direct | DNS lookup required |
| Speed | Slightly faster | May be slower |
| IPv6 equivalent | ::1 | localhost |

**Explanation:**
- **127.0.0.1**: Loopback IP address - apni machine ko point karta hai
- **localhost**: Hostname jo /etc/hosts mein 127.0.0.1 pe map hota hai
- Dono same machine ko refer karte hain
- MySQL mein localhost socket use karta hai, 127.0.0.1 TCP/IP use karta hai

---

### Q6: What is entity_ds_host in MoquiDevConf.xml?

**Answer:**
```xml
<default-property name="entity_ds_host" value="127.0.0.1"/>
```

- **entity_ds_host**: Database server ka host address
- **127.0.0.1**: Local machine pe database hai
- **Production mein**: Actual server IP hoga (e.g., 192.168.1.100)

**Other datasource properties:**
- `entity_ds_port`: Database port (MySQL: 3306)
- `entity_ds_database`: Database name (moqui)
- `entity_ds_user`: Database username
- `entity_ds_password`: Database password

---

### Q7: What is XA Transaction? Why does Moqui need XA_RECOVER_ADMIN?

**Answer:**

**XA Transaction:**
- **XA**: eXtended Architecture - distributed transaction standard
- Multiple databases mein atomic operations ke liye
- **Two-Phase Commit Protocol:**
  1. **Prepare Phase**: Sab databases se confirm - "Ready ho?"
  2. **Commit Phase**: Sab mein commit - "Ab save karo"

**Why Moqui needs it:**
- Moqui uses **Bitronix Transaction Manager**
- Bitronix XA transactions use karta hai
- MySQL 8.0+ mein XA RECOVER command ke liye privilege chahiye

**Error without privilege:**
```
XAER_RMERR: Fatal error occurred in the transaction branch
```

**Solution:**
```sql
GRANT XA_RECOVER_ADMIN ON *.* TO 'moqui'@'localhost';
GRANT PROCESS ON *.* TO 'moqui'@'localhost';
FLUSH PRIVILEGES;
```

---

### Q8: What is the JDBC URL format for MySQL?

**Answer:**
```
jdbc:mysql://host:port/database?param1=value1&param2=value2
```

**Example:**
```
jdbc:mysql://127.0.0.1:3306/moqui?autoReconnect=true&useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=US/Pacific
```

**Parameters explained:**
| Parameter | Purpose |
|-----------|---------|
| autoReconnect=true | Connection drop hone pe reconnect karo |
| useUnicode=true | Unicode support enable karo |
| characterEncoding=UTF-8 | Character encoding set karo |
| useSSL=false | SSL disable (development mein) |
| allowPublicKeyRetrieval=true | Public key authentication allow karo |
| serverTimezone=US/Pacific | Timezone set karo |

---

===============================================================================================
## SECTION 2: GRADLE QUESTIONS
===============================================================================================

### Q9: What is Gradle and why is it used in Moqui?

**Answer:**
- **Gradle**: Build automation tool for Java projects
- **Purpose in Moqui:**
  - Dependencies download karna
  - Code compile karna
  - WAR file create karna
  - Tasks run karna (load, run, etc.)

**Common Gradle commands:**
```bash
./gradlew load      # Load seed data
./gradlew run       # Run Moqui server
./gradlew build     # Build WAR file
./gradlew clean     # Clean build files
./gradlew classes   # Compile classes only
```

---

### Q10: What does `./gradlew load` do?

**Answer:**
1. **Compiles** all Java/Groovy code
2. **Initializes** database tables (DDL)
3. **Loads seed data** from XML files
4. **Creates** default users and configurations

**Data types loaded:**
- `seed`: Core framework data
- `seed-initial`: Initial setup data
- `install`: Installation data
- `demo`: Demo/test data

**Command with specific type:**
```bash
./gradlew load -Ptypes=seed,seed-initial
```

---

===============================================================================================
## SECTION 3: MOQUI ARCHITECTURE QUESTIONS
===============================================================================================

### Q11: What is the basic architecture of Moqui Framework?

**Answer:**
```
┌─────────────────────────────────────────────────┐
│                  PRESENTATION                    │
│         (Screens - XML based UI)                 │
├─────────────────────────────────────────────────┤
│                   SERVICES                       │
│    (Business Logic - XML/Groovy services)        │
├─────────────────────────────────────────────────┤
│                   ENTITIES                       │
│      (Data Layer - XML entity definitions)       │
├─────────────────────────────────────────────────┤
│                   DATABASE                       │
│           (MySQL, PostgreSQL, H2)                │
└─────────────────────────────────────────────────┘
```

**Three layers:**
1. **Entity Layer**: Database tables define karta hai
2. **Service Layer**: Business logic contain karta hai
3. **Screen Layer**: User interface define karta hai

---

### Q12: What is an Entity in Moqui?

**Answer:**
- Entity = Database table ka XML representation
- Fields = Table columns
- Relationships = Foreign keys

**Example:**
```xml
<entity entity-name="Person" package="party">
    <field name="partyId" type="id" is-pk="true"/>
    <field name="firstName" type="text-medium"/>
    <field name="lastName" type="text-medium"/>
    
    <relationship type="one" related="party.Party">
        <key-map field-name="partyId"/>
    </relationship>
</entity>
```

**Explanation:**
- `entity-name`: Table ka naam
- `package`: Namespace (party.Person ban jayega)
- `field`: Column definition
- `is-pk`: Primary key marker
- `relationship`: Foreign key relationship

---

### Q13: What is a Service in Moqui?

**Answer:**
- Service = Reusable business logic unit
- Input parameters leta hai, output return karta hai
- Two types: XML services and Groovy services

**XML Service Example:**
```xml
<service verb="create" noun="Person">
    <in-parameters>
        <parameter name="firstName" required="true"/>
    </in-parameters>
    <out-parameters>
        <parameter name="partyId"/>
    </out-parameters>
    <actions>
        <!-- Logic here -->
    </actions>
</service>
```

**Service naming:** `package.FileName.verb#Noun`
Example: `party.PartyServices.create#Person`

---

### Q14: What is ExecutionContext (ec)?

**Answer:**
ExecutionContext Moqui ka central object hai jo runtime pe available hota hai.

**Sub-objects:**
| Object | Purpose | Example |
|--------|---------|---------|
| ec.context | Input parameters | ec.context.partyId |
| ec.entity | Database operations | ec.entity.find("Entity") |
| ec.message | Error/success messages | ec.message.addError("msg") |
| ec.user | Current user info | ec.user.userId |
| ec.service | Call other services | ec.service.sync().name("...").call() |
| ec.resource | File/template access | ec.resource.getLocationReference() |
| ec.transaction | Transaction control | ec.transaction.begin() |
| ec.cache | Caching operations | ec.cache.get("cacheName") |

---

### Q15: Difference between XML Service and Groovy Service?

**Answer:**

| Aspect | XML Service | Groovy Service |
|--------|-------------|----------------|
| Syntax | Declarative XML | Imperative code |
| Complexity | Simple operations | Complex logic |
| Loops | Limited | Full support |
| Debugging | Harder | Easier |
| IDE Support | Limited | Full autocomplete |
| Use case | CRUD operations | Business logic |

**When to use XML:**
- Simple create/read/update/delete
- Basic validations
- Entity operations

**When to use Groovy:**
- Complex calculations
- External API calls
- Loops and iterations
- Error handling with try-catch

---

### Q16: What is allow-remote="true" in service definition?

**Answer:**
```xml
<service verb="create" noun="Person" allow-remote="true">
```

- **Purpose**: Service ko REST API se accessible banata hai
- **Without it**: Service sirf internal calls ke liye available
- **Security**: Sensitive services ko allow-remote="false" rakho

**REST URL pattern:**
```
/rest/s1/{api-name}/{resource}
```

---

===============================================================================================
## SECTION 4: REST API QUESTIONS
===============================================================================================

### Q17: What is REST API?

**Answer:**
- **REST**: Representational State Transfer
- **API**: Application Programming Interface
- Web services ka architectural style

**Principles:**
1. **Stateless**: Har request independent hoti hai
2. **Client-Server**: Frontend aur backend alag hain
3. **Uniform Interface**: Standard HTTP methods
4. **Cacheable**: Responses cache ho sakte hain

**HTTP Methods:**
| Method | Purpose | CRUD |
|--------|---------|------|
| GET | Retrieve data | Read |
| POST | Create new data | Create |
| PUT | Full update | Update |
| PATCH | Partial update | Update |
| DELETE | Remove data | Delete |

---

### Q18: How to test REST API in Postman?

**Answer:**

**Step 1: Setup**
- URL: `http://localhost:8080/rest/s1/party/persons`
- Method: POST (for create)

**Step 2: Headers**
```
Content-Type: application/json
Authorization: Basic YWRtaW46YWRtaW4=
```

**Authorization header:**
- "YWRtaW46YWRtaW4=" = base64("admin:admin")
- Format: Basic base64(username:password)

**Step 3: Body (JSON)**
```json
{
    "partyId": "PARTY001",
    "firstName": "Rahul",
    "lastName": "Sharma"
}
```

**Step 4: Send and verify response**

---

### Q19: What are HTTP Status Codes?

**Answer:**

| Code | Meaning | When used |
|------|---------|-----------|
| 200 | OK | Success |
| 201 | Created | Resource created |
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | No/invalid auth |
| 403 | Forbidden | No permission |
| 404 | Not Found | Resource missing |
| 500 | Server Error | Internal error |

---

===============================================================================================
## SECTION 5: ENTITY RELATIONSHIP QUESTIONS
===============================================================================================

### Q20: What is the relationship between Party and Person?

**Answer:**
```
┌─────────────┐         ┌─────────────┐
│   PARTY     │         │   PERSON    │
├─────────────┤         ├─────────────┤
│ partyId(PK) │◄────────│ partyId(PK) │
│ partyType   │   1:1   │ firstName   │
│ createdDate │         │ lastName    │
└─────────────┘         │ dateOfBirth │
                        └─────────────┘
```

- **Party**: Base entity (parent)
- **Person**: Child entity linked via partyId
- **Relationship**: One-to-one
- **Rule**: Person cannot exist without Party

**Why this design?**
- Party can be Person OR Organization
- Separation of concerns
- Flexibility in data model

---

### Q21: What are the relationship types in Moqui?

**Answer:**

| Type | Cardinality | Example |
|------|-------------|---------|
| one | One-to-One | Person → Party |
| many | One-to-Many | Party → ContactMechs |
| one-nofk | One-to-One (no FK) | Loose coupling |
| many-nofk | One-to-Many (no FK) | Loose coupling |

**XML Syntax:**
```xml
<relationship type="one" related="party.Party">
    <key-map field-name="partyId"/>
</relationship>
```

---

===============================================================================================
## SECTION 6: COMMON ERRORS & SOLUTIONS
===============================================================================================

### Error 1: XAER_RMERR: Fatal error occurred in transaction branch

**Cause:** MySQL user doesn't have XA_RECOVER_ADMIN privilege

**Solution:**
```sql
GRANT XA_RECOVER_ADMIN ON *.* TO 'moqui'@'localhost';
GRANT PROCESS ON *.* TO 'moqui'@'localhost';
FLUSH PRIVILEGES;
```

---

### Error 2: Access denied for user 'moqui'@'localhost'

**Cause:** Wrong password or user doesn't exist

**Solution:**
```sql
-- Check if user exists
SELECT user, host FROM mysql.user WHERE user = 'moqui';

-- Create user if not exists
CREATE USER 'moqui'@'localhost' IDENTIFIED BY '@12345abC';
GRANT ALL PRIVILEGES ON moqui.* TO 'moqui'@'localhost';
FLUSH PRIVILEGES;

-- Or reset password
ALTER USER 'moqui'@'localhost' IDENTIFIED BY '@12345abC';
```

---

### Error 3: Unknown database 'moqui'

**Cause:** Database not created

**Solution:**
```sql
CREATE DATABASE moqui CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

### Error 4: Communications link failure / Connection refused

**Cause:** MySQL server not running or wrong host/port

**Solution:**
1. Check if MySQL is running:
```bash
# Windows
net start MySQL80

# Check status
sc query MySQL80
```

2. Verify host and port in MoquiDevConf.xml:
```xml
<default-property name="entity_ds_host" value="127.0.0.1"/>
<default-property name="entity_ds_port" value="3306"/>
```

---

### Error 5: Table 'moqui.SOME_TABLE' doesn't exist

**Cause:** Database tables not created

**Solution:**
```bash
./gradlew load
```

---

### Error 6: Service not found: party.PartyServices.create#Person

**Cause:** Service file not loaded or wrong naming

**Solution:**
1. Check file location: `runtime/component/party/service/party/PartyServices.xml`
2. Check service naming in XML
3. Restart Moqui server
4. Check component registered in MoquiConf.xml

---

### Error 7: Entity not found: party.Person

**Cause:** Entity definition not loaded

**Solution:**
1. Check file: `runtime/component/party/entity/PartyEntities.xml`
2. Check entity-name and package
3. Run `./gradlew load` again

---

### Error 8: Parameter [partyId] is required but was not passed

**Cause:** Required parameter missing in service call

**Solution:**
- In REST API: Include field in JSON body
- In Service Tools: Fill the required field
- In code: Pass the parameter

---

### Error 9: Party with ID 'XYZ' does not exist

**Cause:** Trying to create Person without creating Party first

**Solution:**
Create Party first:
```json
POST /rest/s1/party/parties
{
    "partyId": "PARTY001",
    "partyTypeEnumId": "PtyPerson"
}
```

---

### Error 10: java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver

**Cause:** MySQL JDBC driver JAR not in runtime/lib

**Solution:**
1. Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
2. Copy JAR to: `runtime/lib/mysql-connector-j-8.0.32.jar`
3. Restart Moqui

---

### Error 11: Duplicate entry 'PARTY001' for key 'PRIMARY'

**Cause:** Trying to create record with existing primary key

**Solution:**
- Use different partyId
- Or check if record already exists before creating

---

### Error 12: Cannot add or update a child row: foreign key constraint fails

**Cause:** Parent record doesn't exist

**Solution:**
Create parent record (Party) before child record (Person)

---

### Error 13: SSL connection error

**Cause:** SSL mismatch between client and server

**Solution:**
Add to JDBC URL:
```
useSSL=false&allowPublicKeyRetrieval=true
```

---

### Error 14: The server time zone value 'XXX' is unrecognized

**Cause:** Timezone mismatch

**Solution:**
Add to JDBC URL:
```
serverTimezone=US/Pacific
```
Or your local timezone.

---

### Error 15: Out of memory error during load

**Cause:** JVM heap size too small

**Solution:**
Set in gradle.properties:
```
org.gradle.jvmargs=-Xmx2g -XX:MaxPermSize=512m
```

---

===============================================================================================
## SECTION 7: SCENARIO-BASED QUESTIONS
===============================================================================================

### Scenario 1: Boss asks - "Create a service to validate email before saving"

**Answer approach:**
```groovy
static Map<String, Object> createPersonWithEmail(ExecutionContext ec) {
    String email = ec.context.email
    
    // Email validation regex
    if (!email?.matches("^[A-Za-z0-9+_.-]+@(.+)\$")) {
        ec.message.addError("Invalid email format")
        return [responseMessage: "Validation failed"]
    }
    
    // Check if email already exists
    def existing = ec.entity.find("party.ContactMech")
            .condition("infoString", email)
            .one()
    
    if (existing) {
        ec.message.addError("Email already registered")
        return [responseMessage: "Email exists"]
    }
    
    // Proceed with creation...
}
```

---

### Scenario 2: How would you add a new field to Person entity?

**Answer:**
1. Edit PartyEntities.xml:
```xml
<entity entity-name="Person" package="party">
    <!-- existing fields -->
    <field name="middleName" type="text-medium"/>  <!-- New field -->
</entity>
```

2. Run load to update schema:
```bash
./gradlew load
```

3. Update services to handle new field

---

### Scenario 3: How to call one service from another?

**Answer (Groovy):**
```groovy
// Synchronous call
Map result = ec.service.sync()
        .name("party.PartyServices.create#Person")
        .parameters([partyId: "P001", firstName: "Test"])
        .call()

// Asynchronous call
ec.service.async()
        .name("notification.NotificationServices.send#Email")
        .parameters([email: "test@test.com"])
        .call()
```

---

### Scenario 4: How to handle transactions in Moqui?

**Answer:**
Moqui automatically handles transactions. For manual control:

```groovy
// Begin transaction
boolean beganTransaction = ec.transaction.begin(null)

try {
    // Do operations
    entity1.create()
    entity2.create()
    
    // Commit
    ec.transaction.commit(beganTransaction)
} catch (Exception e) {
    // Rollback on error
    ec.transaction.rollback(beganTransaction, "Error: " + e.message, e)
    throw e
}
```

---

### Scenario 5: How to log debug information?

**Answer:**
```groovy
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class MyService {
    static final Logger logger = LoggerFactory.getLogger(MyService.class)
    
    static Map<String, Object> doSomething(ExecutionContext ec) {
        logger.trace("Very detailed info")    // Most detailed
        logger.debug("Debug info")            // Development
        logger.info("Normal info")            // Production info
        logger.warn("Warning message")        // Potential issues
        logger.error("Error occurred", ex)    // Errors with stacktrace
    }
}
```

---

===============================================================================================
## SECTION 8: QUICK REFERENCE CHEATSHEET
===============================================================================================

### Entity Operations Cheatsheet:
```groovy
// Find one
def entity = ec.entity.find("package.Entity").condition("id", value).one()

// Find list
def list = ec.entity.find("package.Entity").condition("field", value).list()

// Count
long count = ec.entity.find("package.Entity").count()

// Create
def newEntity = ec.entity.makeValue("package.Entity")
newEntity.set("field", value)
newEntity.create()

// Update
existingEntity.set("field", newValue)
existingEntity.update()

// Delete
existingEntity.delete()
```

### Service Call Cheatsheet:
```groovy
// Sync call
Map result = ec.service.sync().name("service.Name").parameters(params).call()

// Async call
ec.service.async().name("service.Name").parameters(params).call()

// With transaction
ec.service.sync().name("service.Name").requireNewTransaction(true).call()
```

### Message Cheatsheet:
```groovy
ec.message.addError("Error message")
ec.message.addMessage("Info message")
ec.message.addPublic("User visible message")
boolean hasError = ec.message.hasError()
```

### Common XML Actions:
```xml
<entity-find-one entity-name="Entity" value-field="result">
    <field-map field-name="id" from="inputId"/>
</entity-find-one>

<entity-find entity-name="Entity" list="resultList">
    <econdition field-name="field" value="value"/>
    <order-by field-name="sortField"/>
</entity-find>

<entity-make-value entity-name="Entity" value-field="newEntity"/>
<entity-set value-field="newEntity" include="all"/>
<entity-create value-field="newEntity"/>

<set field="variable" value="static value"/>
<set field="variable" from="anotherVariable"/>

<if condition="something == null">
    <message error="true">Error!</message>
    <return/>
</if>
```

---

===============================================================================================
## SECTION 9: FINAL TIPS FOR VP INTERVIEW
===============================================================================================

1. **Understand the WHY** - Not just how, but why we do things a certain way

2. **Know your code** - Be able to explain every line you wrote

3. **Hands-on practice** - Run the services, see the errors, fix them

4. **Error handling** - Know common errors and their solutions

5. **Architecture understanding** - Entity → Service → Screen flow

6. **Database basics** - SQL, transactions, relationships

7. **REST API knowledge** - HTTP methods, status codes, testing

8. **Be honest** - If you don't know, say "I'll learn this"

9. **Show enthusiasm** - Talk about what you learned, challenges faced

10. **Ask questions** - Shows you're thinking deeper

---

**Good luck with your evaluation! 🎯**

===============================================================================================

