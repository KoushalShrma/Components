# Party Component - Entity Relationships & Enumerations
# Complete Explanation with Real-Life Examples (Hinglish)

===============================================================================================
## INTRODUCTION - YEH DOCUMENT KIS BAARE MEIN HAI?
===============================================================================================

Yeh document Party component ke **Entity Relationships** aur **Enumerations (Enums)** ko 
detail mein explain karta hai real-life examples ke saath.

**Kya seekhenge is document mein:**
1. Entity Relationship kya hoti hai aur kyun zaroori hai
2. Different types of relationships (one-to-one, one-to-many, many-to-many)
3. Enumeration (Enum) kya hai aur kaise use hota hai
4. Real-life examples har concept ke saath
5. Database level pe kya hota hai (Foreign Keys, Join Tables)

===============================================================================================
## SECTION 1: ENTITY RELATIONSHIP - BASIC CONCEPT
===============================================================================================

### 1.1 Relationship Kya Hai? (What is a Relationship?)

**Simple Definition:**
Relationship do ya zyada entities (tables) ke beech ka connection hai jo batata hai 
ki ek record doosre record se kaise related hai.

**Real-Life Example - Family Relationship:**
```
Sochiye ek Family:
┌─────────────┐         ┌─────────────┐
│   FATHER    │─────────│   CHILD     │
│  (Parent)   │         │  (Dependent)│
└─────────────┘         └─────────────┘
     Rahul      ───────►    Rohan
     
- Rahul (Father) ka ek Child hai Rohan
- Rohan ka Father hai Rahul
- Yeh "relationship" hai - ek record doosre se connected hai
```

**Database Context Mein:**
```
┌─────────────────┐         ┌─────────────────┐
│     PARTY       │         │     PERSON      │
├─────────────────┤         ├─────────────────┤
│ partyId (PK)    │◄────────│ partyId (PK,FK) │
│ partyTypeEnumId │         │ firstName       │
│ createdDate     │         │ lastName        │
└─────────────────┘         │ dateOfBirth     │
                            └─────────────────┘

PK = Primary Key (Unique Identifier)
FK = Foreign Key (Reference to another table)
```

### 1.2 Relationship Kyun Zaroori Hai? (Why Relationships are Important?)

**Without Relationship (GALAT TARIKA):**
```
PERSON Table (Without Relationship):
┌────────┬───────────┬──────────┬─────────────┬──────────────┬─────────────┐
│personId│ firstName │ lastName │ dateOfBirth │ email        │ phone       │
├────────┼───────────┼──────────┼─────────────┼──────────────┼─────────────┤
│ P001   │ Rahul     │ Sharma   │ 1990-05-15  │ r@gmail.com  │ 9876543210  │
│ P001   │ Rahul     │ Sharma   │ 1990-05-15  │ r@yahoo.com  │ 9876543210  │  ← DUPLICATE!
│ P001   │ Rahul     │ Sharma   │ 1990-05-15  │ r@gmail.com  │ 8765432109  │  ← DUPLICATE!
└────────┴───────────┴──────────┴─────────────┴──────────────┴─────────────┘

Problems:
❌ Data duplication (same person multiple times)
❌ Storage waste
❌ Update anomaly (agar name change karna ho toh multiple rows update)
❌ Data inconsistency risk
```

**With Relationship (SAHI TARIKA - Normalized):**
```
PARTY Table:                    PERSON Table:
┌─────────┬──────────┐         ┌─────────┬───────────┬──────────┐
│ partyId │ type     │         │ partyId │ firstName │ lastName │
├─────────┼──────────┤         ├─────────┼───────────┼──────────┤
│ P001    │ PERSON   │◄────────│ P001    │ Rahul     │ Sharma   │
└─────────┴──────────┘         └─────────┴───────────┴──────────┘

CONTACT_MECH Table:             PARTY_CONTACT_MECH Table:
┌──────────┬─────────────┐     ┌─────────┬──────────┬────────────┐
│contactId │ infoString  │     │ partyId │contactId │ fromDate   │
├──────────┼─────────────┤     ├─────────┼──────────┼────────────┤
│ CM001    │ r@gmail.com │◄────│ P001    │ CM001    │ 2024-01-01 │
│ CM002    │ r@yahoo.com │◄────│ P001    │ CM002    │ 2024-01-01 │
│ CM003    │ 9876543210  │◄────│ P001    │ CM003    │ 2024-01-01 │
└──────────┴─────────────┘     └─────────┴──────────┴────────────┘

Benefits:
✅ No data duplication
✅ Easy to update (one place)
✅ Data consistency guaranteed
✅ Flexible - add multiple contacts easily
```

===============================================================================================
## SECTION 2: TYPES OF RELATIONSHIPS IN PARTY COMPONENT
===============================================================================================

### 2.1 ONE-TO-ONE Relationship (Ek-Se-Ek)

**Definition:**
Ek record sirf ek hi doosre record se connected ho sakta hai.

**Party Component Mein Example:**
```xml
<!-- PartyEntities.xml mein -->
<entity entity-name="Person" package="party">
    <field name="partyId" type="id" is-pk="true"/>
    <field name="firstName" type="text-medium"/>
    <field name="lastName" type="text-medium"/>

    <relationship type="one" related="party.Party">
        <key-map field-name="partyId"/>
    </relationship>
</entity>
```

**Explanation Line by Line:**

1. `<relationship type="one" ...>`:
   - `type="one"` = ONE-TO-ONE relationship
   - Ek Person sirf ek Party se linked ho sakta hai

2. `related="party.Party"`:
   - Kis entity se relationship hai
   - `party.Party` = party package ki Party entity

3. `<key-map field-name="partyId"/>`:
   - Kaunsa field link karega
   - Person.partyId = Party.partyId

**Real-Life Analogy - Aadhaar Card:**
```
┌─────────────────────┐         ┌─────────────────────┐
│      CITIZEN        │         │    AADHAAR_CARD     │
│   (Party Entity)    │         │  (Person Entity)    │
├─────────────────────┤         ├─────────────────────┤
│ citizenId: C001     │◄───────►│ aadhaarNo: 1234     │
│ registrationDate    │   1:1   │ name: Rahul Sharma  │
│                     │         │ dob: 1990-05-15     │
└─────────────────────┘         └─────────────────────┘

- Ek Citizen ke paas sirf EK Aadhaar Card hota hai
- Ek Aadhaar Card sirf EK Citizen ka hota hai
- Yeh ONE-TO-ONE relationship hai
```

**Database Level Pe:**
```sql
-- Party Table
CREATE TABLE PARTY (
    PARTY_ID VARCHAR(40) PRIMARY KEY,
    PARTY_TYPE_ENUM_ID VARCHAR(40),
    CREATED_DATE DATETIME
);

-- Person Table (One-to-One with Party)
CREATE TABLE PERSON (
    PARTY_ID VARCHAR(40) PRIMARY KEY,  -- Same as Party's PK
    FIRST_NAME VARCHAR(255),
    LAST_NAME VARCHAR(255),
    DATE_OF_BIRTH DATE,
    FOREIGN KEY (PARTY_ID) REFERENCES PARTY(PARTY_ID)  -- FK Constraint
);

-- Ek Person ke liye pehle Party banana zaroori hai!
```

**Code Example - Service Mein:**
```groovy
// Person create karne se pehle Party check karna
def existingParty = ec.entity.find("party.Party")
        .condition("partyId", partyId)
        .one()

if (existingParty == null) {
    ec.message.addError("Party with ID '${partyId}' does not exist. Create Party first!")
    return
}

// Ab Person create kar sakte hain
def newPerson = ec.entity.makeValue("party.Person")
newPerson.set("partyId", partyId)  // Same ID as Party
newPerson.set("firstName", firstName)
newPerson.create()
```

---

### 2.2 ONE-TO-MANY Relationship (Ek-Se-Bahut)

**Definition:**
Ek record multiple doosre records se connected ho sakta hai, lekin doosra record sirf ek se connected hoga.

**Party Component Mein Example:**
```
┌─────────────────┐         ┌─────────────────────────┐
│     PARTY       │         │    PARTY_CONTACT_MECH   │
├─────────────────┤         ├─────────────────────────┤
│ partyId: P001   │◄────────│ partyId: P001           │
│ Rahul Sharma    │    │    │ contactMechId: CM001    │
└─────────────────┘    │    │ (Email)                 │
                       │    ├─────────────────────────┤
                       ├────│ partyId: P001           │
                       │    │ contactMechId: CM002    │
                       │    │ (Phone)                 │
                       │    ├─────────────────────────┤
                       └────│ partyId: P001           │
                            │ contactMechId: CM003    │
                            │ (Address)               │
                            └─────────────────────────┘

- Ek Party ke paas MULTIPLE contact mechanisms ho sakte hain
- Lekin ek PartyContactMech record sirf EK Party ka hoga
```

**Real-Life Analogy - School & Students:**
```
┌─────────────────────┐         ┌─────────────────────┐
│      SCHOOL         │         │      STUDENTS       │
├─────────────────────┤         ├─────────────────────┤
│ schoolId: SCH001    │◄────────│ studentId: STU001   │
│ name: Delhi Public  │    │    │ name: Rahul         │
│                     │    │    │ schoolId: SCH001    │
└─────────────────────┘    │    ├─────────────────────┤
                           ├────│ studentId: STU002   │
                           │    │ name: Priya         │
                           │    │ schoolId: SCH001    │
                           │    ├─────────────────────┤
                           └────│ studentId: STU003   │
                                │ name: Amit          │
                                │ schoolId: SCH001    │
                                └─────────────────────┘

- Ek School mein BAHUT SAARE Students hote hain (One-to-Many)
- Lekin ek Student sirf EK School mein padhta hai (Many-to-One from student side)
```

**XML Definition:**
```xml
<entity entity-name="PartyContactMech" package="party">
    <field name="partyId" type="id" is-pk="true"/>
    <field name="contactMechId" type="id" is-pk="true"/>
    <field name="fromDate" type="date-time" is-pk="true"/>
    <field name="thruDate" type="date-time"/>

    <!-- Many-to-One: Multiple PartyContactMech → One Party -->
    <relationship type="one" related="party.Party">
        <key-map field-name="partyId"/>
    </relationship>
    
    <!-- Many-to-One: Multiple PartyContactMech → One ContactMech -->
    <relationship type="one" related="party.ContactMech">
        <key-map field-name="contactMechId"/>
    </relationship>
</entity>
```

**Reverse Relationship (Party side se dekhen):**
```
Party Entity ke perspective se:
- Party → PartyContactMech = ONE-TO-MANY
- "Ek Party ke paas multiple contact mechanisms hain"

PartyContactMech Entity ke perspective se:
- PartyContactMech → Party = MANY-TO-ONE
- "Multiple contact mechanism records ek Party ke hain"
```

---

### 2.3 MANY-TO-MANY Relationship (Bahut-Se-Bahut)

**Definition:**
Dono taraf se multiple records connected ho sakte hain.

**Party Component Mein Example - Party & ContactMech:**
```
┌─────────────────┐                           ┌─────────────────┐
│     PARTY       │                           │   CONTACT_MECH  │
├─────────────────┤                           ├─────────────────┤
│ P001 (Rahul)    │◄─────┐     ┌─────────────►│ CM001 (Email1)  │
│                 │      │     │              │                 │
│ P002 (Priya)    │◄──┐  │     │  ┌──────────►│ CM002 (Phone1)  │
│                 │   │  │     │  │           │                 │
│ P003 (Amit)     │◄┐ │  │     │  │  ┌───────►│ CM003 (Address) │
└─────────────────┘ │ │  │     │  │  │        └─────────────────┘
                    │ │  │     │  │  │
                    │ │  │     │  │  │
              ┌─────┴─┴──┴─────┴──┴──┴─────┐
              │   PARTY_CONTACT_MECH       │
              │      (Junction Table)      │
              ├────────────────────────────┤
              │ P001 ←→ CM001 (Rahul-Email)│
              │ P001 ←→ CM002 (Rahul-Phone)│
              │ P002 ←→ CM001 (Priya-Email)│  ← Same email, different party!
              │ P002 ←→ CM003 (Priya-Addr) │
              │ P003 ←→ CM002 (Amit-Phone) │  ← Same phone (family), different party!
              └────────────────────────────┘

- Ek Party ke paas MULTIPLE ContactMechs ho sakte hain
- Ek ContactMech MULTIPLE Parties ka ho sakta hai (shared family phone)
- Junction Table (PartyContactMech) dono ko connect karta hai
```

**Real-Life Analogy - Students & Courses:**
```
┌─────────────────┐                           ┌─────────────────┐
│    STUDENTS     │                           │    COURSES      │
├─────────────────┤                           ├─────────────────┤
│ Rahul           │◄─────┐     ┌─────────────►│ Mathematics     │
│                 │      │     │              │                 │
│ Priya           │◄──┐  │     │  ┌──────────►│ Physics         │
│                 │   │  │     │  │           │                 │
│ Amit            │◄┐ │  │     │  │  ┌───────►│ Chemistry       │
└─────────────────┘ │ │  │     │  │  │        └─────────────────┘
                    │ │  │     │  │  │
              ┌─────┴─┴──┴─────┴──┴──┴─────┐
              │    STUDENT_ENROLLMENT      │
              │     (Junction Table)       │
              ├────────────────────────────┤
              │ Rahul  ←→ Mathematics      │
              │ Rahul  ←→ Physics          │
              │ Priya  ←→ Mathematics      │  ← Same course, different students
              │ Priya  ←→ Chemistry        │
              │ Amit   ←→ Physics          │
              │ Amit   ←→ Chemistry        │
              └────────────────────────────┘

- Ek Student MULTIPLE Courses le sakta hai
- Ek Course mein MULTIPLE Students hote hain
- STUDENT_ENROLLMENT = Junction/Bridge Table
```

**Junction Table (Bridge Table) Kya Hai?**

Junction Table wo table hai jo Many-to-Many relationship ko implement karti hai.
Is table mein dono tables ki foreign keys hoti hain.

```sql
-- Junction Table Structure
CREATE TABLE PARTY_CONTACT_MECH (
    PARTY_ID VARCHAR(40),
    CONTACT_MECH_ID VARCHAR(40),
    FROM_DATE DATETIME,
    THRU_DATE DATETIME,
    
    PRIMARY KEY (PARTY_ID, CONTACT_MECH_ID, FROM_DATE),  -- Composite PK
    FOREIGN KEY (PARTY_ID) REFERENCES PARTY(PARTY_ID),
    FOREIGN KEY (CONTACT_MECH_ID) REFERENCES CONTACT_MECH(CONTACT_MECH_ID)
);
```

**Composite Primary Key Explanation:**
```
PartyContactMech mein 3 fields milke Primary Key banate hain:
1. partyId         - Kaunsi Party
2. contactMechId   - Kaunsa Contact
3. fromDate        - Kab se valid

Kyun 3 fields?
- Same Party + Same ContactMech different time periods mein ho sakta hai
- Example: Rahul ne phone number 2020 mein use kiya, 2021 mein band kiya, 2023 mein phir use kiya

┌─────────┬──────────────┬─────────────┬─────────────┐
│ partyId │ contactMechId│  fromDate   │   thruDate  │
├─────────┼──────────────┼─────────────┼─────────────┤
│ P001    │ CM002        │ 2020-01-01  │ 2021-06-30  │  ← Old usage
│ P001    │ CM002        │ 2023-01-01  │ NULL        │  ← Current usage
└─────────┴──────────────┴─────────────┴─────────────┘
```

===============================================================================================
## SECTION 3: RELATIONSHIP ATTRIBUTES IN DETAIL
===============================================================================================

### 3.1 type Attribute

```xml
<relationship type="one" related="party.Party">
```

| Type Value | Meaning | Example |
|------------|---------|---------|
| `type="one"` | Many-to-One ya One-to-One | Person → Party |
| `type="many"` | One-to-Many | Party → Person (reverse) |
| `type="one-nofk"` | One-to-One without FK constraint | Loose coupling |

**type="one" vs type="many":**
```
Person Entity mein:
<relationship type="one" related="party.Party">
    → Person se Party jaana hai
    → Multiple Persons ek Party ki taraf point kar sakte hain
    → Database mein: Person table mein FK hoga

Party Entity mein (agar define karein):
<relationship type="many" related="party.Person">
    → Party se saare Persons dekhna hai
    → Ek Party ke multiple Persons ho sakte hain
    → Database mein: Koi new FK nahi, reverse lookup
```

### 3.2 related Attribute

```xml
<relationship type="one" related="party.Party">
```

**Format:** `package.EntityName`

| Value | Meaning |
|-------|---------|
| `party.Party` | party package ki Party entity |
| `party.Person` | party package ki Person entity |
| `moqui.basic.Enumeration` | Moqui framework ki Enumeration entity |

### 3.3 key-map Element

```xml
<relationship type="one" related="party.Party">
    <key-map field-name="partyId"/>
</relationship>
```

**Simple Key-Map:**
- `field-name="partyId"` = Current entity ka field
- Related entity ka same name field se match hoga
- Person.partyId → Party.partyId

**Complex Key-Map (Different Field Names):**
```xml
<relationship type="one" title="PartyType" related="moqui.basic.Enumeration">
    <key-map field-name="partyTypeEnumId" related="enumId"/>
</relationship>
```

- `field-name="partyTypeEnumId"` = Current entity (Party) ka field
- `related="enumId"` = Related entity (Enumeration) ka field
- Party.partyTypeEnumId → Enumeration.enumId

### 3.4 title Attribute

```xml
<relationship type="one" title="PartyType" related="moqui.basic.Enumeration">
```

**Purpose:**
- Relationship ko unique naam dena
- Multiple relationships same entity se ho toh differentiate karna

**Example - Multiple Enum References:**
```xml
<entity entity-name="Party" package="party">
    <field name="partyTypeEnumId" type="id"/>
    <field name="statusEnumId" type="id"/>

    <!-- First relationship to Enumeration -->
    <relationship type="one" title="PartyType" related="moqui.basic.Enumeration">
        <key-map field-name="partyTypeEnumId" related="enumId"/>
    </relationship>
    
    <!-- Second relationship to SAME Enumeration entity -->
    <relationship type="one" title="Status" related="moqui.basic.Enumeration">
        <key-map field-name="statusEnumId" related="enumId"/>
    </relationship>
</entity>
```

**Real-Life Analogy:**
```
Sochiye ek Person ke 2 addresses hain:

Person:
- name: Rahul
- homeAddressId: ADDR001  ──► "Home" Address
- officeAddressId: ADDR002 ──► "Office" Address

Dono Address entity ki taraf point karte hain, lekin title different hai!
```

### 3.5 short-alias Attribute

```xml
<relationship type="one" title="PartyType" related="moqui.basic.Enumeration" short-alias="partyType">
```

**Purpose:**
- Code mein shorter name use karna
- API response mein cleaner field name

**Usage in Code:**
```groovy
// Without short-alias
def party = ec.entity.find("party.Party").condition("partyId", "P001").one()
def partyType = party.findRelatedOne("PartyType#moqui.basic.Enumeration", null, false)

// With short-alias
def partyType = party.partyType  // Direct access!
```

===============================================================================================
## SECTION 4: ENUMERATION (ENUM) - COMPLETE GUIDE
===============================================================================================

### 4.1 Enumeration Kya Hai? (What is Enumeration?)

**Definition:**
Enumeration ek predefined list of values hai jo ek field mein aa sakti hain.
Yeh dropdown/select options ki tarah hai.

**Real-Life Analogy - Traffic Light:**
```
Traffic Light ke sirf 3 states ho sakte hain:
┌─────────────────────┐
│   TRAFFIC_LIGHT     │
├─────────────────────┤
│  🔴 RED    (Stop)   │
│  🟡 YELLOW (Wait)   │
│  🟢 GREEN  (Go)     │
└─────────────────────┘

- Yeh ENUM hai - fixed values
- Traffic light PURPLE nahi ho sakti!
- Invalid value allowed nahi hai
```

**Party Component Mein Enums:**
```xml
<!-- PartyEnums.xml mein -->

<!-- Party Type Enum -->
<moqui.basic.EnumerationType enumTypeId="PartyType" description="Party Type"/>
<moqui.basic.Enumeration enumId="PERSON" enumTypeId="PartyType" description="Person"/>
<moqui.basic.Enumeration enumId="PARTY_GROUP" enumTypeId="PartyType" description="Party Group"/>

<!-- Contact Mechanism Type Enum -->
<moqui.basic.EnumerationType enumTypeId="ContactMechType" description="Contact Mechanism Type"/>
<moqui.basic.Enumeration enumId="EMAIL" enumTypeId="ContactMechType" description="Email"/>
<moqui.basic.Enumeration enumId="TELECOM_NUMBER" enumTypeId="ContactMechType" description="Phone Number"/>
<moqui.basic.Enumeration enumId="POSTAL_ADDRESS" enumTypeId="ContactMechType" description="Postal Address"/>
```

### 4.2 EnumerationType vs Enumeration

**EnumerationType (Category/Group):**
```xml
<moqui.basic.EnumerationType enumTypeId="PartyType" description="Party Type"/>
```
- Yeh CATEGORY define karta hai
- Group of related enum values
- Example: "PartyType" = Party ke types ka group

**Enumeration (Actual Values):**
```xml
<moqui.basic.Enumeration enumId="PERSON" enumTypeId="PartyType" description="Person"/>
<moqui.basic.Enumeration enumId="PARTY_GROUP" enumTypeId="PartyType" description="Party Group"/>
```
- Yeh ACTUAL VALUES hain
- `enumTypeId` se category se linked
- Example: PERSON aur PARTY_GROUP dono PartyType category ke values hain

**Visual Representation:**
```
┌─────────────────────────────────────────────────────────────┐
│                    ENUMERATION_TYPE                         │
│                    (Category Table)                         │
├─────────────────────────────────────────────────────────────┤
│ enumTypeId      │ description                               │
├─────────────────┼───────────────────────────────────────────┤
│ PartyType       │ Party Type                                │
│ ContactMechType │ Contact Mechanism Type                    │
└─────────────────┴───────────────────────────────────────────┘
        │                           │
        │                           │
        ▼                           ▼
┌───────────────────────┐   ┌───────────────────────┐
│ PartyType Values      │   │ ContactMechType Values│
├───────────────────────┤   ├───────────────────────┤
│ PERSON                │   │ EMAIL                 │
│ PARTY_GROUP           │   │ TELECOM_NUMBER        │
└───────────────────────┘   │ POSTAL_ADDRESS        │
                            └───────────────────────┘
```

### 4.3 Party Component Ke Enums - Detailed Explanation

#### 4.3.1 PartyType Enum

```xml
<moqui.basic.EnumerationType enumTypeId="PartyType" description="Party Type"/>
<moqui.basic.Enumeration enumId="PERSON" enumTypeId="PartyType" description="Person"/>
<moqui.basic.Enumeration enumId="PARTY_GROUP" enumTypeId="PartyType" description="Party Group"/>
```

**Purpose:**
Party entity do types ki ho sakti hai:
1. **PERSON** - Individual human (Vyakti)
2. **PARTY_GROUP** - Organization/Company/Group

**Real-Life Example:**
```
Bank Account Holders:
┌─────────────────────────────────────────────────────────────┐
│                       PARTY Table                           │
├──────────┬─────────────────┬────────────────────────────────┤
│ partyId  │ partyTypeEnumId │ Description                    │
├──────────┼─────────────────┼────────────────────────────────┤
│ P001     │ PERSON          │ Rahul Sharma (Individual)      │
│ P002     │ PERSON          │ Priya Singh (Individual)       │
│ P003     │ PARTY_GROUP     │ TCS Ltd (Company)              │
│ P004     │ PARTY_GROUP     │ Sharma & Sons (Partnership)    │
└──────────┴─────────────────┴────────────────────────────────┘

- PERSON type ke Party ka detail PERSON table mein hoga
- PARTY_GROUP type ke Party ka detail PARTY_GROUP table mein hoga
```

**Why Use Enum Instead of Text?**
```
❌ GALAT (Text Field):
partyTypeEnumId = "person"     ← lowercase
partyTypeEnumId = "Person"     ← Mixed case
partyTypeEnumId = "PERSN"      ← Typo
partyTypeEnumId = "Individual" ← Different word

✅ SAHI (Enum):
partyTypeEnumId = "PERSON"     ← Only valid value
partyTypeEnumId = "PARTY_GROUP"← Only valid value

Benefits:
1. Data consistency guaranteed
2. No typos possible
3. Easy validation
4. Dropdown options automatic
5. Reporting easy
```

#### 4.3.2 ContactMechType Enum

```xml
<moqui.basic.EnumerationType enumTypeId="ContactMechType" description="Contact Mechanism Type"/>
<moqui.basic.Enumeration enumId="EMAIL" enumTypeId="ContactMechType" description="Email"/>
<moqui.basic.Enumeration enumId="TELECOM_NUMBER" enumTypeId="ContactMechType" description="Phone Number"/>
<moqui.basic.Enumeration enumId="POSTAL_ADDRESS" enumTypeId="ContactMechType" description="Postal Address"/>
```

**Purpose:**
ContactMech (Contact Mechanism) ke different types define karna.

**Real-Life Example:**
```
Rahul ke Contact Details:
┌─────────────────────────────────────────────────────────────────────┐
│                      CONTACT_MECH Table                             │
├──────────────┬─────────────────────┬────────────────────────────────┤
│contactMechId │ contactMechTypeEnumId│ infoString                    │
├──────────────┼─────────────────────┼────────────────────────────────┤
│ CM001        │ EMAIL               │ rahul.sharma@gmail.com         │
│ CM002        │ EMAIL               │ rahul.work@company.com         │
│ CM003        │ TELECOM_NUMBER      │ +91-9876543210                 │
│ CM004        │ TELECOM_NUMBER      │ +91-11-23456789 (Landline)     │
│ CM005        │ POSTAL_ADDRESS      │ 123, MG Road, Delhi - 110001   │
└──────────────┴─────────────────────┴────────────────────────────────┘

Enum se pata chalta hai ki contact kaunse type ka hai:
- EMAIL → Email address hai
- TELECOM_NUMBER → Phone/Mobile number hai
- POSTAL_ADDRESS → Physical address hai
```

**Code Mein Use:**
```groovy
// Contact Mech type ke basis pe different validation
def contactMech = ec.entity.find("party.ContactMech")
        .condition("contactMechId", contactMechId)
        .one()

String type = contactMech.contactMechTypeEnumId

if (type == "EMAIL") {
    // Email format validation
    if (!infoString.contains("@")) {
        ec.message.addError("Invalid email format!")
    }
} else if (type == "TELECOM_NUMBER") {
    // Phone number validation
    if (!infoString.matches("^[0-9+\\-\\s]+\$")) {
        ec.message.addError("Invalid phone number format!")
    }
} else if (type == "POSTAL_ADDRESS") {
    // Address validation
    if (infoString.length() < 10) {
        ec.message.addError("Address too short!")
    }
}
```

### 4.4 Enum Relationship in Entity

```xml
<entity entity-name="Party" package="party">
    <field name="partyId" type="id" is-pk="true"/>
    <field name="partyTypeEnumId" type="id"/>

    <relationship type="one" title="PartyType" related="moqui.basic.Enumeration" short-alias="partyType">
        <key-map field-name="partyTypeEnumId" related="enumId"/>
    </relationship>
</entity>
```

**Line by Line Explanation:**

1. `<field name="partyTypeEnumId" type="id"/>`:
   - Enum value store karne ka field
   - Type "id" hai (VARCHAR)
   - Actual value: "PERSON" ya "PARTY_GROUP"

2. `<relationship type="one" title="PartyType" related="moqui.basic.Enumeration">`:
   - Moqui ki built-in Enumeration entity se relationship
   - `title="PartyType"` - Unique identifier
   - `type="one"` - Ek Party ka ek hi type hoga

3. `<key-map field-name="partyTypeEnumId" related="enumId"/>`:
   - Party.partyTypeEnumId → Enumeration.enumId
   - Different field names isliye explicit mapping

4. `short-alias="partyType"`:
   - Code mein `party.partyType` se access kar sakte hain

**How It Works - Database Level:**
```sql
-- Party table mein sirf enumId store hota hai
SELECT * FROM PARTY WHERE PARTY_ID = 'P001';
┌──────────┬─────────────────┬─────────────┐
│ PARTY_ID │ PARTY_TYPE_ENUM │
├──────────┼─────────────────┼─────────────┤
│ P001     │ PERSON          │  ← Sirf ID store hai
└──────────┴─────────────────┴─────────────┘

-- Enum ki full details Enumeration table mein hai
SELECT * FROM ENUMERATION WHERE ENUM_ID = 'PERSON';
┌──────────┬─────────────┬─────────────┐
│ ENUM_ID  │ ENUM_TYPE_ID│ DESCRIPTION │
├──────────┼─────────────┼─────────────┤
│ PERSON   │ PartyType   │ Person      │
└──────────┴─────────────┴─────────────┘

-- JOIN karke full data milta hai
SELECT p.PARTY_ID, e.DESCRIPTION as PARTY_TYPE
FROM PARTY p
JOIN ENUMERATION e ON p.PARTY_TYPE_ENUM_ID = e.ENUM_ID
WHERE p.PARTY_ID = 'P001';
┌──────────┬────────────┐
│ PARTY_ID │ PARTY_TYPE │
├──────────┼────────────┤
│ P001     │ Person     │  ← Human-readable description
└──────────┴────────────┘
```

===============================================================================================
## SECTION 5: ENTITY RELATIONSHIP DIAGRAM (ERD)
===============================================================================================

### 5.1 Complete Party Component ERD

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         PARTY COMPONENT - ERD                                │
└─────────────────────────────────────────────────────────────────────────────┘

                            ┌─────────────────┐
                            │  ENUMERATION    │
                            │  (Moqui Core)   │
                            ├─────────────────┤
                            │ enumId (PK)     │
                            │ enumTypeId      │
                            │ description     │
                            └────────┬────────┘
                                     │
              ┌──────────────────────┼──────────────────────┐
              │                      │                      │
              ▼                      ▼                      ▼
    ┌─────────────────┐    ┌─────────────────┐    (Other Enums)
    │   PartyType     │    │ContactMechType  │
    │ ─────────────── │    │ ─────────────── │
    │ • PERSON        │    │ • EMAIL         │
    │ • PARTY_GROUP   │    │ • TELECOM_NUMBER│
    └────────┬────────┘    │ • POSTAL_ADDRESS│
             │             └────────┬────────┘
             │                      │
             ▼                      ▼
┌────────────────────────┐    ┌────────────────────────┐
│        PARTY           │    │     CONTACT_MECH       │
├────────────────────────┤    ├────────────────────────┤
│ partyId (PK)           │    │ contactMechId (PK)     │
│ partyTypeEnumId (FK)───┼──► │ contactMechTypeEnumId  │◄──┘
│ createdDate            │    │ infoString             │
└───────────┬────────────┘    │ createdDate            │
            │                 └───────────┬────────────┘
            │                             │
    ┌───────┴───────┐                     │
    │               │                     │
    ▼               ▼                     │
┌────────────┐ ┌────────────┐             │
│  PERSON    │ │PARTY_GROUP │             │
├────────────┤ ├────────────┤             │
│partyId(PK) │ │partyId(PK) │             │
│firstName   │ │groupName   │             │
│lastName    │ │description │             │
│dateOfBirth │ │            │             │
└────────────┘ └────────────┘             │
    │                                     │
    │         ┌───────────────────────────┘
    │         │
    ▼         ▼
┌─────────────────────────────┐
│    PARTY_CONTACT_MECH       │
│     (Junction Table)        │
├─────────────────────────────┤
│ partyId (PK, FK)      ──────┼──► PARTY
│ contactMechId (PK, FK)──────┼──► CONTACT_MECH
│ fromDate (PK)               │
│ thruDate                    │
└─────────────────────────────┘

LEGEND:
───────
PK = Primary Key
FK = Foreign Key
──► = Relationship direction
```

### 5.2 Relationship Summary Table

| From Entity | To Entity | Relationship Type | Description |
|-------------|-----------|-------------------|-------------|
| Party | Enumeration | Many-to-One | Party type reference |
| Person | Party | One-to-One | Person extends Party |
| PartyGroup | Party | One-to-One | PartyGroup extends Party |
| ContactMech | Enumeration | Many-to-One | Contact type reference |
| PartyContactMech | Party | Many-to-One | Links contact to party |
| PartyContactMech | ContactMech | Many-to-One | Links party to contact |
| Party | ContactMech | Many-to-Many | Via PartyContactMech |

---

### 5.3 VISUAL ER DIAGRAM (SVG) - Party Component

Neeche ek detailed SVG diagram hai jo Party Component ki saari entities aur unke relationships ko visually explain karta hai.
Har entity ke saath real-life example bhi diya gaya hai taaki samajhne mein aasaani ho.

```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 900" style="font-family: Arial, sans-serif;">
  
  <!-- Background -->
  <rect width="1200" height="900" fill="#f8f9fa"/>
  
  <!-- Title -->
  <text x="600" y="35" text-anchor="middle" font-size="24" font-weight="bold" fill="#2c3e50">
    🗂️ PARTY COMPONENT - ENTITY RELATIONSHIP DIAGRAM (ERD)
  </text>
  <text x="600" y="58" text-anchor="middle" font-size="14" fill="#7f8c8d">
    Hinglish Explanation with Real-Life Examples | Moqui Framework
  </text>
  
  <!-- Legend Box -->
  <rect x="20" y="75" width="280" height="130" rx="8" fill="#fff" stroke="#bdc3c7" stroke-width="2"/>
  <text x="35" y="95" font-size="14" font-weight="bold" fill="#2c3e50">📋 LEGEND (Symbols ka Matlab):</text>
  
  <!-- PK Symbol -->
  <rect x="35" y="105" width="20" height="15" fill="#e74c3c" rx="2"/>
  <text x="60" y="117" font-size="11" fill="#333">PK = Primary Key (Unique ID)</text>
  
  <!-- FK Symbol -->
  <rect x="35" y="125" width="20" height="15" fill="#3498db" rx="2"/>
  <text x="60" y="137" font-size="11" fill="#333">FK = Foreign Key (Reference)</text>
  
  <!-- Relationship Lines -->
  <line x1="35" y1="152" x2="55" y2="152" stroke="#27ae60" stroke-width="3"/>
  <text x="60" y="157" font-size="11" fill="#333">─── = One-to-One (1:1)</text>
  
  <line x1="35" y1="172" x2="55" y2="172" stroke="#9b59b6" stroke-width="2" stroke-dasharray="5,3"/>
  <text x="60" y="177" font-size="11" fill="#333">- - - = Many-to-Many (M:N)</text>
  
  <line x1="35" y1="192" x2="55" y2="192" stroke="#e67e22" stroke-width="2"/>
  <text x="60" y="197" font-size="11" fill="#333">─── = One-to-Many (1:N)</text>
  
  <!-- ==================== ENUMERATION ENTITY ==================== -->
  <g transform="translate(460, 80)">
    <!-- Entity Box -->
    <rect width="280" height="140" rx="10" fill="#fff" stroke="#9b59b6" stroke-width="3"/>
    <rect width="280" height="35" rx="10" fill="#9b59b6"/>
    <text x="140" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      📚 ENUMERATION (Moqui Core)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 enumId</tspan> (PK) - "PERSON", "EMAIL"
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      <tspan fill="#3498db">📎 enumTypeId</tspan> - "PartyType", "ContactMechType"
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      📝 description - "Person", "Email Address"
    </text>
    
    <!-- Example Box -->
    <rect x="10" y="105" width="260" height="28" rx="5" fill="#f5e6ff" stroke="#9b59b6"/>
    <text x="20" y="123" font-size="10" fill="#6c3483">
      💡 Example: Traffic Light = RED, YELLOW, GREEN (Fixed Values)
    </text>
  </g>
  
  <!-- ==================== PARTY ENTITY ==================== -->
  <g transform="translate(80, 280)">
    <!-- Entity Box -->
    <rect width="300" height="170" rx="10" fill="#fff" stroke="#3498db" stroke-width="3"/>
    <rect width="300" height="35" rx="10" fill="#3498db"/>
    <text x="150" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      👥 PARTY (Main Entity)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 partyId</tspan> (PK) - "P001", "P002"
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      <tspan fill="#3498db">📎 partyTypeEnumId</tspan> (FK) → Enumeration
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      📅 createdDate - "2024-01-15 10:30:00"
    </text>
    
    <!-- Hinglish Explanation -->
    <rect x="10" y="110" width="280" height="50" rx="5" fill="#e8f4fd" stroke="#3498db"/>
    <text x="20" y="128" font-size="10" fill="#1a5276">
      💡 PARTY = Koi bhi entity jo system mein participate kare
    </text>
    <text x="20" y="142" font-size="10" fill="#1a5276">
      🏠 Real-Life: Bank Account Holder (Person ya Company)
    </text>
    <text x="20" y="156" font-size="10" fill="#1a5276">
      📌 Yeh BASE entity hai - Person/PartyGroup isse extend karte hain
    </text>
  </g>
  
  <!-- ==================== PERSON ENTITY ==================== -->
  <g transform="translate(80, 500)">
    <!-- Entity Box -->
    <rect width="300" height="170" rx="10" fill="#fff" stroke="#27ae60" stroke-width="3"/>
    <rect width="300" height="35" rx="10" fill="#27ae60"/>
    <text x="150" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      🧑 PERSON (Individual)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 partyId</tspan> (PK, FK) → Party
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      👤 firstName - "Rahul", "Priya"
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      👤 lastName - "Sharma", "Singh"
    </text>
    <text x="15" y="115" font-size="12" fill="#333">
      🎂 dateOfBirth - "1990-05-15"
    </text>
    
    <!-- Hinglish Explanation -->
    <rect x="10" y="130" width="280" height="32" rx="5" fill="#e8f8f0" stroke="#27ae60"/>
    <text x="20" y="148" font-size="10" fill="#1e8449">
      💡 PERSON = Individual human (Vyakti)
    </text>
    <text x="20" y="160" font-size="10" fill="#1e8449">
      🏠 Real-Life: Aadhaar Card holder, Bank Customer
    </text>
  </g>
  
  <!-- ==================== PARTY_GROUP ENTITY ==================== -->
  <g transform="translate(80, 710)">
    <!-- Entity Box -->
    <rect width="300" height="150" rx="10" fill="#fff" stroke="#f39c12" stroke-width="3"/>
    <rect width="300" height="35" rx="10" fill="#f39c12"/>
    <text x="150" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      🏢 PARTY_GROUP (Organization)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 partyId</tspan> (PK, FK) → Party
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      🏛️ groupName - "TCS Ltd", "Infosys"
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      📝 description - "IT Services Company"
    </text>
    
    <!-- Hinglish Explanation -->
    <rect x="10" y="110" width="280" height="32" rx="5" fill="#fef5e7" stroke="#f39c12"/>
    <text x="20" y="128" font-size="10" fill="#9a7d0a">
      💡 PARTY_GROUP = Company/Organization/Team
    </text>
    <text x="20" y="140" font-size="10" fill="#9a7d0a">
      🏠 Real-Life: Company, NGO, Government Dept
    </text>
  </g>
  
  <!-- ==================== CONTACT_MECH ENTITY ==================== -->
  <g transform="translate(820, 280)">
    <!-- Entity Box -->
    <rect width="300" height="170" rx="10" fill="#fff" stroke="#e74c3c" stroke-width="3"/>
    <rect width="300" height="35" rx="10" fill="#e74c3c"/>
    <text x="150" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      📞 CONTACT_MECH (Contact Info)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 contactMechId</tspan> (PK) - "CM001"
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      <tspan fill="#3498db">📎 contactMechTypeEnumId</tspan> (FK)
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      📧 infoString - "rahul@gmail.com"
    </text>
    <text x="15" y="115" font-size="12" fill="#333">
      📅 createdDate - "2024-01-15"
    </text>
    
    <!-- Hinglish Explanation -->
    <rect x="10" y="130" width="280" height="32" rx="5" fill="#fdedec" stroke="#e74c3c"/>
    <text x="20" y="148" font-size="10" fill="#922b21">
      💡 CONTACT_MECH = Contact ka mechanism/method
    </text>
    <text x="20" y="160" font-size="10" fill="#922b21">
      🏠 Real-Life: Email, Phone, Address (Contact ke types)
    </text>
  </g>
  
  <!-- ==================== PARTY_CONTACT_MECH (Junction Table) ==================== -->
  <g transform="translate(450, 530)">
    <!-- Entity Box -->
    <rect width="320" height="200" rx="10" fill="#fff" stroke="#8e44ad" stroke-width="3"/>
    <rect width="320" height="35" rx="10" fill="#8e44ad"/>
    <text x="160" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      🔗 PARTY_CONTACT_MECH (Junction)
    </text>
    
    <!-- Fields -->
    <text x="15" y="55" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 partyId</tspan> (PK, FK) → Party
    </text>
    <text x="15" y="75" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 contactMechId</tspan> (PK, FK) → ContactMech
    </text>
    <text x="15" y="95" font-size="12" fill="#333">
      <tspan fill="#e74c3c" font-weight="bold">🔑 fromDate</tspan> (PK) - "2024-01-01"
    </text>
    <text x="15" y="115" font-size="12" fill="#333">
      📅 thruDate - "2024-12-31" (NULL = active)
    </text>
    
    <!-- Hinglish Explanation -->
    <rect x="10" y="130" width="300" height="62" rx="5" fill="#f4ecf7" stroke="#8e44ad"/>
    <text x="20" y="148" font-size="10" fill="#5b2c6f">
      💡 JUNCTION TABLE = Many-to-Many ke liye bridge
    </text>
    <text x="20" y="162" font-size="10" fill="#5b2c6f">
      🔗 Party ←→ ContactMech ko connect karta hai
    </text>
    <text x="20" y="176" font-size="10" fill="#5b2c6f">
      🏠 Real-Life: Student-Course Enrollment Table
    </text>
    <text x="20" y="190" font-size="10" fill="#5b2c6f">
      📌 Composite PK: partyId + contactMechId + fromDate
    </text>
  </g>
  
  <!-- ==================== RELATIONSHIP LINES ==================== -->
  
  <!-- Party to Enumeration (partyTypeEnumId) -->
  <line x1="380" y1="320" x2="460" y2="180" stroke="#9b59b6" stroke-width="2" marker-end="url(#arrowPurple)"/>
  <text x="400" y="250" font-size="10" fill="#9b59b6" transform="rotate(-45, 400, 250)">
    partyTypeEnumId → enumId
  </text>
  
  <!-- ContactMech to Enumeration (contactMechTypeEnumId) -->
  <line x1="820" y1="320" x2="740" y2="180" stroke="#9b59b6" stroke-width="2" marker-end="url(#arrowPurple)"/>
  <text x="760" y="250" font-size="10" fill="#9b59b6" transform="rotate(45, 760, 250)">
    contactMechTypeEnumId → enumId
  </text>
  
  <!-- Person to Party (One-to-One) -->
  <line x1="230" y1="500" x2="230" y2="450" stroke="#27ae60" stroke-width="3" marker-end="url(#arrowGreen)"/>
  <rect x="175" y="460" width="110" height="25" rx="5" fill="#e8f8f0" stroke="#27ae60"/>
  <text x="230" y="477" text-anchor="middle" font-size="10" fill="#1e8449" font-weight="bold">
    1:1 (One-to-One)
  </text>
  
  <!-- PartyGroup to Party (One-to-One) -->
  <line x1="230" y1="710" x2="230" y2="670" stroke="#f39c12" stroke-width="3"/>
  <line x1="230" y1="670" x2="230" y2="450" stroke="#27ae60" stroke-width="3" stroke-dasharray="8,4"/>
  <rect x="175" y="680" width="110" height="25" rx="5" fill="#fef5e7" stroke="#f39c12"/>
  <text x="230" y="697" text-anchor="middle" font-size="10" fill="#9a7d0a" font-weight="bold">
    1:1 (One-to-One)
  </text>
  
  <!-- Party to PartyContactMech (One-to-Many) -->
  <line x1="380" y1="380" x2="450" y2="560" stroke="#e67e22" stroke-width="2" marker-end="url(#arrowOrange)"/>
  <rect x="380" y="460" width="80" height="20" rx="5" fill="#fef5e7" stroke="#e67e22"/>
  <text x="420" y="474" text-anchor="middle" font-size="9" fill="#9a7d0a" font-weight="bold">
    1:N (One→Many)
  </text>
  
  <!-- ContactMech to PartyContactMech (One-to-Many) -->
  <line x1="820" y1="400" x2="770" y2="560" stroke="#e67e22" stroke-width="2" marker-end="url(#arrowOrange)"/>
  <rect x="770" y="470" width="80" height="20" rx="5" fill="#fef5e7" stroke="#e67e22"/>
  <text x="810" y="484" text-anchor="middle" font-size="9" fill="#9a7d0a" font-weight="bold">
    1:N (One→Many)
  </text>
  
  <!-- Many-to-Many indicator (Party ↔ ContactMech via Junction) -->
  <rect x="480" y="755" width="280" height="70" rx="8" fill="#f4ecf7" stroke="#8e44ad" stroke-width="2"/>
  <text x="620" y="775" text-anchor="middle" font-size="12" fill="#5b2c6f" font-weight="bold">
    🔄 MANY-TO-MANY RELATIONSHIP
  </text>
  <text x="620" y="795" text-anchor="middle" font-size="10" fill="#5b2c6f">
    Party ←→ ContactMech (via PartyContactMech)
  </text>
  <text x="620" y="812" text-anchor="middle" font-size="10" fill="#5b2c6f">
    Ek Party ke multiple Contacts, Ek Contact multiple Parties ka
  </text>
  
  <!-- Arrow Markers -->
  <defs>
    <marker id="arrowGreen" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto">
      <path d="M0,0 L0,6 L9,3 z" fill="#27ae60"/>
    </marker>
    <marker id="arrowOrange" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto">
      <path d="M0,0 L0,6 L9,3 z" fill="#e67e22"/>
    </marker>
    <marker id="arrowPurple" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto">
      <path d="M0,0 L0,6 L9,3 z" fill="#9b59b6"/>
    </marker>
  </defs>
  
  <!-- ==================== ENUM VALUES BOXES ==================== -->
  
  <!-- PartyType Enum Values -->
  <g transform="translate(320, 120)">
    <rect width="120" height="70" rx="5" fill="#fff" stroke="#9b59b6" stroke-width="2"/>
    <text x="60" y="18" text-anchor="middle" font-size="10" fill="#9b59b6" font-weight="bold">PartyType Values:</text>
    <text x="15" y="35" font-size="10" fill="#333">• PERSON 👤</text>
    <text x="15" y="50" font-size="10" fill="#333">• PARTY_GROUP 🏢</text>
    <text x="15" y="65" font-size="10" fill="#666" font-style="italic">(Fixed options)</text>
  </g>
  
  <!-- ContactMechType Enum Values -->
  <g transform="translate(760, 120)">
    <rect width="140" height="85" rx="5" fill="#fff" stroke="#9b59b6" stroke-width="2"/>
    <text x="70" y="18" text-anchor="middle" font-size="10" fill="#9b59b6" font-weight="bold">ContactMechType Values:</text>
    <text x="15" y="35" font-size="10" fill="#333">• EMAIL 📧</text>
    <text x="15" y="50" font-size="10" fill="#333">• TELECOM_NUMBER 📞</text>
    <text x="15" y="65" font-size="10" fill="#333">• POSTAL_ADDRESS 🏠</text>
    <text x="15" y="80" font-size="10" fill="#666" font-style="italic">(Fixed options)</text>
  </g>
  
  <!-- ==================== REAL-LIFE EXAMPLE BOX ==================== -->
  <g transform="translate(820, 530)">
    <rect width="300" height="200" rx="10" fill="#fff" stroke="#16a085" stroke-width="3"/>
    <rect width="300" height="35" rx="10" fill="#16a085"/>
    <text x="150" y="24" text-anchor="middle" font-size="14" font-weight="bold" fill="#fff">
      🏠 REAL-LIFE EXAMPLE
    </text>
    
    <text x="15" y="55" font-size="11" fill="#333" font-weight="bold">Scenario: Rahul ka Profile</text>
    
    <text x="15" y="75" font-size="10" fill="#333">1️⃣ PARTY: partyId="P001", type="PERSON"</text>
    <text x="15" y="90" font-size="10" fill="#333">2️⃣ PERSON: "Rahul Sharma", DOB: 1990</text>
    <text x="15" y="105" font-size="10" fill="#333">3️⃣ CONTACT_MECH:</text>
    <text x="30" y="118" font-size="9" fill="#666">• CM001: EMAIL → rahul@gmail.com</text>
    <text x="30" y="131" font-size="9" fill="#666">• CM002: PHONE → 9876543210</text>
    <text x="30" y="144" font-size="9" fill="#666">• CM003: ADDRESS → Delhi</text>
    <text x="15" y="160" font-size="10" fill="#333">4️⃣ PARTY_CONTACT_MECH:</text>
    <text x="30" y="173" font-size="9" fill="#666">• P001 ↔ CM001 (Email link)</text>
    <text x="30" y="186" font-size="9" fill="#666">• P001 ↔ CM002 (Phone link)</text>
    <text x="30" y="199" font-size="9" fill="#666">• P001 ↔ CM003 (Address link)</text>
  </g>
  
  <!-- Footer -->
  <text x="600" y="880" text-anchor="middle" font-size="12" fill="#7f8c8d">
    📌 Yeh diagram Party Component ki complete structure dikhata hai | Created for Moqui Framework Learning
  </text>
  
</svg>
```

---

### 5.4 ER DIAGRAM - DETAILED FLOW EXPLANATION (Hinglish)

Upar diye gaye SVG diagram ko samajhne ke liye neeche step-by-step explanation hai:

#### 📊 DIAGRAM FLOW - Kaise Padhein?

```
STEP 1: ENUMERATION (Top Center) - Sabse Pehle
═══════════════════════════════════════════════
┌─────────────────────────────────────────────────┐
│         📚 ENUMERATION (Moqui Core)             │
│  ─────────────────────────────────────────────  │
│  Yeh Moqui ki built-in entity hai              │
│  Fixed values store karti hai                   │
│                                                 │
│  PartyType Values:        ContactMechType:      │
│  • PERSON 👤              • EMAIL 📧            │
│  • PARTY_GROUP 🏢         • TELECOM_NUMBER 📞   │
│                           • POSTAL_ADDRESS 🏠   │
└─────────────────────────────────────────────────┘
                    │
    ┌───────────────┴───────────────┐
    │                               │
    ▼                               ▼

STEP 2: MAIN ENTITIES (Middle Layer)
═══════════════════════════════════════════════
┌─────────────────────┐     ┌─────────────────────┐
│     👥 PARTY        │     │   📞 CONTACT_MECH   │
│  ─────────────────  │     │  ─────────────────  │
│  Main entity hai    │     │  Contact info store │
│  Person ya Company  │     │  Email, Phone, Addr │
│  dono isse extend   │     │                     │
│  karte hain         │     │                     │
└─────────┬───────────┘     └──────────┬──────────┘
          │                            │
    ┌─────┴─────┐                      │
    │           │                      │
    ▼           ▼                      │
┌────────┐ ┌──────────┐               │
│ PERSON │ │PARTY_GRP │               │
│  👤    │ │   🏢     │               │
│Individual│ │Company │               │
└────┬───┘ └────┬─────┘               │
     │          │                      │
     └────┬─────┘                      │
          │                            │
          ▼                            ▼

STEP 3: JUNCTION TABLE (Bottom - Many-to-Many)
═══════════════════════════════════════════════
┌─────────────────────────────────────────────────┐
│       🔗 PARTY_CONTACT_MECH (Junction)          │
│  ─────────────────────────────────────────────  │
│  Party aur ContactMech ko connect karta hai     │
│  Many-to-Many relationship implement karta hai  │
│                                                 │
│  Composite PK: partyId + contactMechId + fromDate│
└─────────────────────────────────────────────────┘
```

#### 🔄 RELATIONSHIP TYPES EXPLAINED:

```
1️⃣ ONE-TO-ONE (1:1) - Ek-Se-Ek
════════════════════════════════
   PARTY ◄────────► PERSON
   
   • Ek Party ka sirf ek Person record
   • partyId dono mein same hai
   • Real-Life: Aadhaar ↔ Citizen


2️⃣ ONE-TO-MANY (1:N) - Ek-Se-Bahut  
════════════════════════════════
   PARTY ────────►► PARTY_CONTACT_MECH
   
   • Ek Party ke multiple contacts
   • Lekin ek link sirf ek Party ka
   • Real-Life: School → Students


3️⃣ MANY-TO-MANY (M:N) - Bahut-Se-Bahut
════════════════════════════════
   PARTY ◄────────►► CONTACT_MECH
         (via Junction Table)
   
   • Ek Party ke multiple Contacts
   • Ek Contact multiple Parties ka
   • Junction Table se implement
   • Real-Life: Students ↔ Courses
```

#### 📋 COMPLETE DATA FLOW EXAMPLE:

```
Scenario: "Rahul Sharma" ka profile banana hai

STEP 1: Create PARTY
┌─────────────────────────────────────┐
│ partyId = "P001"                    │
│ partyTypeEnumId = "PERSON"   ──────►│─── Links to ENUMERATION
│ createdDate = "2024-01-15"          │
└─────────────────────────────────────┘

STEP 2: Create PERSON (extends Party)
┌─────────────────────────────────────┐
│ partyId = "P001"             ──────►│─── Links to PARTY
│ firstName = "Rahul"                 │
│ lastName = "Sharma"                 │
│ dateOfBirth = "1990-05-15"          │
└─────────────────────────────────────┘

STEP 3: Create CONTACT_MECH (multiple)
┌─────────────────────────────────────┐
│ contactMechId = "CM001"             │
│ contactMechTypeEnumId = "EMAIL" ───►│─── Links to ENUMERATION
│ infoString = "rahul@gmail.com"      │
├─────────────────────────────────────┤
│ contactMechId = "CM002"             │
│ contactMechTypeEnumId = "TELECOM"──►│─── Links to ENUMERATION
│ infoString = "9876543210"           │
└─────────────────────────────────────┘

STEP 4: Link via PARTY_CONTACT_MECH
┌─────────────────────────────────────┐
│ partyId = "P001"             ──────►│─── Links to PARTY
│ contactMechId = "CM001"      ──────►│─── Links to CONTACT_MECH
│ fromDate = "2024-01-15"             │
│ thruDate = NULL (active)            │
├─────────────────────────────────────┤
│ partyId = "P001"             ──────►│─── Links to PARTY
│ contactMechId = "CM002"      ──────►│─── Links to CONTACT_MECH
│ fromDate = "2024-01-15"             │
│ thruDate = NULL (active)            │
└─────────────────────────────────────┘

FINAL RESULT:
═════════════
Rahul Sharma (P001) ke paas:
✅ 1 Party record
✅ 1 Person record (linked to Party)
✅ 2 ContactMech records (Email + Phone)
✅ 2 PartyContactMech records (linking Party to Contacts)
```

===============================================================================================
## SECTION 6: PRACTICAL CODE EXAMPLES
===============================================================================================

### 6.1 Creating Party with Type (Using Enum)

```groovy
// Service: Create Party with proper enum type
def createPartyWithType(ExecutionContext ec) {
    String partyId = ec.context.partyId
    String partyType = ec.context.partyType  // "PERSON" or "PARTY_GROUP"
    
    // Validate enum value exists
    def enumValue = ec.entity.find("moqui.basic.Enumeration")
            .condition("enumId", partyType)
            .condition("enumTypeId", "PartyType")
            .one()
    
    if (enumValue == null) {
        ec.message.addError("Invalid party type: ${partyType}. Must be PERSON or PARTY_GROUP")
        return [success: false]
    }
    
    // Create Party
    def newParty = ec.entity.makeValue("party.Party")
    newParty.set("partyId", partyId)
    newParty.set("partyTypeEnumId", partyType)
    newParty.set("createdDate", ec.user.nowTimestamp)
    newParty.create()
    
    return [success: true, partyId: partyId, partyType: partyType]
}
```

### 6.2 Getting Party with Related Enum Description

```groovy
// Get Party with human-readable type description
def getPartyWithTypeDescription(ExecutionContext ec) {
    String partyId = ec.context.partyId
    
    def party = ec.entity.find("party.Party")
            .condition("partyId", partyId)
            .one()
    
    if (party == null) {
        ec.message.addError("Party not found: ${partyId}")
        return null
    }
    
    // Get related enum using short-alias
    def partyTypeEnum = party.partyType  // short-alias se access
    
    // Ya manually relationship traverse karein
    // def partyTypeEnum = party.findRelatedOne("PartyType#moqui.basic.Enumeration", null, false)
    
    return [
        partyId: party.partyId,
        partyTypeEnumId: party.partyTypeEnumId,
        partyTypeDescription: partyTypeEnum?.description,  // Human-readable
        createdDate: party.createdDate
    ]
}
```

### 6.3 Creating Contact with Type Validation

```groovy
// Create ContactMech with type-specific validation
def createContactMech(ExecutionContext ec) {
    String contactMechId = ec.context.contactMechId
    String contactType = ec.context.contactMechTypeEnumId
    String infoString = ec.context.infoString
    
    // Type-specific validation
    switch(contactType) {
        case "EMAIL":
            if (!infoString.matches("^[A-Za-z0-9+_.-]+@(.+)\$")) {
                ec.message.addError("Invalid email format: ${infoString}")
                return [success: false]
            }
            break
            
        case "TELECOM_NUMBER":
            if (!infoString.matches("^[0-9+\\-\\s()]+\$")) {
                ec.message.addError("Invalid phone format: ${infoString}")
                return [success: false]
            }
            break
            
        case "POSTAL_ADDRESS":
            if (infoString.length() < 10) {
                ec.message.addError("Address too short")
                return [success: false]
            }
            break
            
        default:
            ec.message.addError("Unknown contact type: ${contactType}")
            return [success: false]
    }
    
    // Create ContactMech
    def newContact = ec.entity.makeValue("party.ContactMech")
    newContact.set("contactMechId", contactMechId)
    newContact.set("contactMechTypeEnumId", contactType)
    newContact.set("infoString", infoString)
    newContact.set("createdDate", ec.user.nowTimestamp)
    newContact.create()
    
    return [success: true, contactMechId: contactMechId]
}
```

### 6.4 Linking Party to Contact (Many-to-Many via Junction)

```groovy
// Link Party to ContactMech
def linkPartyToContact(ExecutionContext ec) {
    String partyId = ec.context.partyId
    String contactMechId = ec.context.contactMechId
    
    // Verify Party exists
    def party = ec.entity.find("party.Party")
            .condition("partyId", partyId)
            .one()
    if (party == null) {
        ec.message.addError("Party not found: ${partyId}")
        return [success: false]
    }
    
    // Verify ContactMech exists
    def contact = ec.entity.find("party.ContactMech")
            .condition("contactMechId", contactMechId)
            .one()
    if (contact == null) {
        ec.message.addError("ContactMech not found: ${contactMechId}")
        return [success: false]
    }
    
    // Create link in junction table
    def link = ec.entity.makeValue("party.PartyContactMech")
    link.set("partyId", partyId)
    link.set("contactMechId", contactMechId)
    link.set("fromDate", ec.user.nowTimestamp)
    link.set("thruDate", null)  // Currently active
    link.create()
    
    return [
        success: true,
        message: "Linked ${partyId} to ${contactMechId}",
        contactType: contact.contactMechTypeEnumId
    ]
}
```

### 6.5 Getting All Contacts for a Party (Traversing Relationships)

```groovy
// Get all contacts for a party
def getPartyContacts(ExecutionContext ec) {
    String partyId = ec.context.partyId
    
    // Find all active PartyContactMech links
    def links = ec.entity.find("party.PartyContactMech")
            .condition("partyId", partyId)
            .conditionDate("fromDate", "thruDate", ec.user.nowTimestamp)  // Only active
            .list()
    
    def contacts = []
    
    links.each { link ->
        // Get related ContactMech
        def contact = link.findRelatedOne("party.ContactMech", null, false)
        
        // Get contact type description
        def contactType = contact.findRelatedOne("ContactMechType#moqui.basic.Enumeration", null, false)
        
        contacts.add([
            contactMechId: contact.contactMechId,
            type: contact.contactMechTypeEnumId,
            typeDescription: contactType?.description,
            value: contact.infoString,
            activeFrom: link.fromDate
        ])
    }
    
    return [
        partyId: partyId,
        totalContacts: contacts.size(),
        contacts: contacts
    ]
}
```

===============================================================================================
## SECTION 7: VP INTERVIEW QUESTIONS - RELATIONSHIPS & ENUMS
===============================================================================================

### Q1: One-to-One aur One-to-Many relationship mein kya difference hai?

**Answer:**
```
ONE-TO-ONE (Ek-Se-Ek):
- Ek record sirf ek doosre record se linked
- Example: Person ↔ Party
  - Ek Person ka sirf ek Party record
  - Ek Party (PERSON type) ka sirf ek Person record
- Primary Key same hota hai dono tables mein

ONE-TO-MANY (Ek-Se-Bahut):
- Ek record multiple doosre records se linked ho sakta hai, lekin doosra record sirf ek se connected hoga
- Example: Party → PartyContactMech
  - Ek Party ke multiple contact mechanisms ho sakte hain
  - Lekin ek PartyContactMech record sirf EK Party ka hoga
- Foreign Key child table mein hota hai
```

---

### Q2: Junction Table (Bridge Table) kya hai aur kab use hoti hai?

**Answer:**
```
Junction Table Many-to-Many relationship implement karne ke liye use hoti hai.

Example: PartyContactMech
- Party aur ContactMech ke beech Many-to-Many hai
- Ek Party ke multiple Contacts ho sakte hain
- Ek Contact multiple Parties ka ho sakta hai (family phone)

Structure:
- Dono parent tables ki Foreign Keys hoti hain
- Additional fields bhi ho sakte hain (fromDate, thruDate)
- Composite Primary Key common
```

---

### Q3: Enumeration use karne ke kya benefits hain?

**Answer:**
```
1. DATA CONSISTENCY:
   - Fixed values hi allowed hain
   - Typos impossible (PERSN instead of PERSON)

2. VALIDATION:
   - Automatic validation
   - Invalid values reject ho jaate hain

3. DOCUMENTATION:
   - Description field mein meaning store
   - Self-documenting code

4. UI INTEGRATION:
   - Dropdowns automatically populate
   - User ko options dikhaana easy

5. REPORTING:
   - Group by enum easy hai
   - Consistent categorization

6. MAINTAINABILITY:
   - Ek jagah change karo, everywhere reflect
   - Central control
```

---

### Q4: key-map mein field-name aur related kab different hote hain?

**Answer:**
```
Jab dono entities mein field ka naam DIFFERENT ho:

Example - Party to Enumeration:
<relationship type="one" related="moqui.basic.Enumeration">
    <key-map field-name="partyTypeEnumId" related="enumId"/>
</relationship>

- Party mein field: partyTypeEnumId
- Enumeration mein field: enumId
- Dono ka naam different hai, isliye explicit mapping

Jab naam SAME ho:
<relationship type="one" related="party.Party">
    <key-map field-name="partyId"/>  <!-- related not needed -->
</relationship>

- Person mein field: partyId
- Party mein field: partyId
- Same naam, toh sirf field-name kaafi hai
```

---

### Q5: type="one" aur type="one-nofk" mein kya difference hai?

**Answer:**
```
type="one":
- Database mein Foreign Key constraint create hota hai
- Referential integrity enforced by database
- Delete karne pe error aayega agar referenced record hai
- Strict relationship

type="one-nofk":
- No Foreign Key constraint in database
- Application level pe relationship define hai
- Database independent hai
- Loose coupling
- Useful for cross-database relationships

Example:
<relationship type="one-nofk" related="other.ExternalEntity">
    <key-map field-name="externalId"/>
</relationship>

Kab use karein one-nofk:
- External system reference
- Legacy database integration
- Optional/soft relationships
```

---

### Q6: Composite Primary Key kya hai aur PartyContactMech mein kyun use hui?

**Answer:**
```
Composite Primary Key = Multiple fields milke Primary Key banate hain

PartyContactMech mein:
- partyId (PK)
- contactMechId (PK)  
- fromDate (PK)

Kyun 3 fields?

Scenario: Rahul ka phone number history
┌─────────┬──────────────┬─────────────┬─────────────┐
│ partyId │ contactMechId│  fromDate   │   thruDate  │
├─────────┼──────────────┼─────────────┼─────────────┤
│ P001    │ CM002        │ 2020-01-01  │ 2021-06-30  │  ← Old
│ P001    │ CM002        │ 2023-01-01  │ NULL        │  ← Current
└─────────┴──────────────┴─────────────┴─────────────┘

- Same Party + Same Contact + Different Time = Valid
- History maintain ho sakti hai
- Audit trail possible
- fromDate ke bina duplicate ban jaata
```

===============================================================================================
## SECTION 8: COMMON MISTAKES & BEST PRACTICES
===============================================================================================

### 8.1 Common Mistakes

**Mistake 1: Creating Person without Party**
```groovy
// ❌ GALAT - Party nahi banayi pehle
def newPerson = ec.entity.makeValue("party.Person")
newPerson.set("partyId", "P001")
newPerson.set("firstName", "Rahul")
newPerson.create()  // ERROR! Foreign key violation

// ✅ SAHI - Pehle Party banao
def newParty = ec.entity.makeValue("party.Party")
newParty.set("partyId", "P001")
newParty.set("partyTypeEnumId", "PERSON")
newParty.create()

def newPerson = ec.entity.makeValue("party.Person")
newPerson.set("partyId", "P001")
newPerson.set("firstName", "Rahul")
newPerson.create()  // SUCCESS!
```

**Mistake 2: Using Invalid Enum Value**
```groovy
// ❌ GALAT - Invalid enum value
newParty.set("partyTypeEnumId", "INDIVIDUAL")  // Doesn't exist!

// ✅ SAHI - Valid enum value
newParty.set("partyTypeEnumId", "PERSON")  // Correct!
```

**Mistake 3: Not Checking Relationship Before Delete**
```groovy
// ❌ GALAT - Direct delete
ec.entity.find("party.Party").condition("partyId", "P001").one().delete()
// ERROR if Person record exists!

// ✅ SAHI - Check relationships first
def party = ec.entity.find("party.Party").condition("partyId", "P001").one()
def person = ec.entity.find("party.Person").condition("partyId", "P001").one()
if (person != null) {
    person.delete()  // Delete child first
}
party.delete()  // Then delete parent
```

### 8.2 Best Practices

```
1. ALWAYS validate enum values before using
2. CREATE parent records before child records
3. DELETE child records before parent records
4. USE meaningful enum IDs (PERSON not P, EMAIL not E)
5. DOCUMENT relationships in comments
6. USE short-alias for frequently accessed relationships
7. CHECK for null when traversing relationships
8. USE conditionDate for temporal relationships (fromDate/thruDate)
```

===============================================================================================
## SUMMARY - KEY POINTS TO REMEMBER
===============================================================================================

```
RELATIONSHIPS:
1. One-to-One: Person ↔ Party (same PK, extension pattern)
2. One-to-Many: Party → PartyContactMech (FK in child)
3. Many-to-Many: Party ↔ ContactMech (via Junction Table)

ENUMERATIONS:
1. EnumerationType = Category (PartyType, ContactMechType)
2. Enumeration = Values (PERSON, EMAIL, etc.)
3. Always validate enum before use
4. Use for fixed, predefined values

KEY ATTRIBUTES:
1. type="one" vs type="many" - direction of relationship
2. related="package.Entity" - target entity
3. key-map - field mapping
4. title - unique identifier for multiple relationships
5. short-alias - code shortcut

JUNCTION TABLE:
1. Implements Many-to-Many
2. Contains FKs from both tables
3. Can have additional fields (dates, status)
4. Composite Primary Key common
```

===============================================================================================

Good luck with your VP interview! 🚀

Yeh document thoroughly padho aur examples practice karo!

===============================================================================================

