/*
===============================================================================================
FILE: createPersonGroovy.groovy
LOCATION: runtime/component/party/service/party/
PURPOSE: Groovy script for creating Person (Assignment Step 2)

MOQUI TUTORIAL PART 3 REFERENCE:
- This is a script-based service implementation
- Similar to createTutorial.groovy shown in Moqui Tutorial
- Script is called from service definition with type="script"

ASSIGNMENT STEP 2 REQUIREMENTS:
✓ Validate that partyId, firstName, and lastName are provided
✓ Return an error if any required parameter is missing
✓ Verify that a Party record exists for the given partyId
✓ Ensure the Person is created only if the Party exists
✓ Accept and process any additional parameters
✓ Return the response string: "Person [firstName] [lastName] created successfully!"

EXPLANATION IN HINGLISH:
- Yeh script Moqui Tutorial Part 3 ke pattern ko follow karti hai
  (This script follows the pattern from Moqui Tutorial Part 3)
- ec variable ExecutionContext hai - Moqui ka main API object
  (ec variable is ExecutionContext - Moqui's main API object)
- Input parameters directly variables ki tarah available hain
  (Input parameters are directly available as variables)
===============================================================================================
*/

/*
===============================================================================================
COMPARISON WITH MOQUI TUTORIAL:

TUTORIAL CODE (createTutorial.groovy):
-----------------------------------------
def tutorial = ec.entity.makeValue("tutorial.Tutorial")
tutorial.setFields(context, true, null, null)
if (!tutorial.tutorialId) tutorial.setSequencedIdPrimary()
tutorial.create()

OUR CODE (createPersonGroovy.groovy):
-----------------------------------------
Same pattern but with additional validation for Party relationship
===============================================================================================
*/

// =============================================================================================
// STEP 1: VALIDATION (Assignment Requirement)
// "Validate that partyId, firstName, and lastName are provided"
// "Return an error if any required parameter is missing"
// =============================================================================================

// Note: required="true" in XML service definition already handles this
// But we add extra validation for demonstration and safety

if (!partyId) {
    ec.message.addError("partyId is required - partyId zaroori hai")
    return  // Stop execution - Execution rok do
}

if (!firstName) {
    ec.message.addError("firstName is required - firstName zaroori hai")
    return
}

if (!lastName) {
    ec.message.addError("lastName is required - lastName zaroori hai")
    return
}

// =============================================================================================
// STEP 2: VERIFY PARTY EXISTS (Assignment Requirement)
// "Verify that a Party record exists for the given partyId"
// =============================================================================================

/*
ec.entity.find("entity.Name") - EntityFind object return karta hai
.condition("fieldName", value) - WHERE clause add karta hai
.one() - Single record fetch karta hai (null if not found)

SQL Equivalent:
SELECT * FROM PARTY WHERE PARTY_ID = ? LIMIT 1
*/
def existingParty = ec.entity.find("party.Party")
        .condition("partyId", partyId)
        .one()

// Agar Party nahi mili toh error do aur return karo
// (If Party not found, give error and return)
if (existingParty == null) {
    ec.message.addError("Party with ID '${partyId}' does not exist. Please create a Party first before creating a Person.")
    return
}

// =============================================================================================
// STEP 3: CHECK DUPLICATE PERSON
// Ek Party ke liye sirf ek Person ho sakta hai (One-to-One relationship)
// =============================================================================================

def existingPerson = ec.entity.find("party.Person")
        .condition("partyId", partyId)
        .one()

if (existingPerson != null) {
    ec.message.addError("A Person already exists for Party ID '${partyId}'. Cannot create duplicate Person.")
    return
}



// to check if party group exist for the same party id

def existingPartyGroup = ec.entity.find("party.PartyGroup")
        .condition("partyId", partyId)
        .one()

if (existingPartyGroup != null) {
    ec.message.addError("A Party Group already exists for Party ID '${partyId}'. Cannot create duplicate Party Group.")
    return
}

// =============================================================================================
// STEP 4: CREATE PERSON (Assignment Requirement)
// "Ensure the Person is created only if the Party exists"
// "Accept and process any additional parameters"
// =============================================================================================

/*
MOQUI TUTORIAL PATTERN:
def tutorial = ec.entity.makeValue("tutorial.Tutorial")
tutorial.setFields(context, true, null, null)
if (!tutorial.tutorialId) tutorial.setSequencedIdPrimary()
tutorial.create()

OUR PATTERN (same approach):
*/

// Create empty Person entity value
// Person entity ka empty object banao memory mein
def person = ec.entity.makeValue("party.Person")

// Copy all matching fields from context (input parameters)
// context se saare matching fields copy karo
// setFields(sourceMap, setIfEmpty, namePrefix, pks)
// - sourceMap: context (input parameters ka Map)
// - setIfEmpty: true (empty values bhi set karo)
// - namePrefix: null (no prefix to strip)
// - pks: null (include primary keys)
person.setFields(context, true, null, null)

// Insert into database
// Database mein record insert karo
person.create()

// =============================================================================================
// STEP 5: SET RESPONSE MESSAGE (Assignment Requirement)
// "Return the response string: Person [firstName] [lastName] created successfully!"
// =============================================================================================

// Output parameters are set by assigning to variables
// Output parameters variables mein assign karke set hote hain
// responseMessage is defined as out-parameter in service definition
responseMessage = "Person ${firstName} ${lastName} created successfully Koushal!"

// partyId is automatically available as output (same name as input)

/*
===============================================================================================
HOW TO USE THIS SCRIPT IN SERVICE DEFINITION:

In PartyServices.xml, add this service definition:

<service verb="create" noun="PersonGroovy" type="script"
        location="component://party/service/party/createPersonGroovy.groovy">
    <in-parameters>
        <parameter name="partyId" type="text-medium" required="true"/>
        <parameter name="firstName" type="text-medium" required="true"/>
        <parameter name="lastName" type="text-medium" required="true"/>
        <parameter name="dateOfBirth" type="date"/>
    </in-parameters>
    <out-parameters>
        <parameter name="responseMessage" type="text-long"/>
        <parameter name="partyId" type="text-medium"/>
    </out-parameters>
</service>

Service Name: party.PartyServices.create#PersonGroovy
===============================================================================================
*/

/*
===============================================================================================
GROOVY TIPS FOR BEGINNERS (Moqui Context):

1. ec.entity - EntityFacade for database operations
   ec.entity.find("entity.Name")     - Find records
   ec.entity.makeValue("entity.Name") - Create new entity object

2. ec.message - MessageFacade for errors/messages
   ec.message.addError("error")      - Add error message
   ec.message.addMessage("info")     - Add info message
   ec.message.hasError()             - Check if errors exist

3. ec.user - UserFacade for user info
   ec.user.userId                    - Current user's ID
   ec.user.username                  - Current user's username

4. ec.service - ServiceFacade for calling other services
   ec.service.sync().name("service.Name").parameters(params).call()

5. context - Map containing all input parameters
   context.partyId                   - Access specific parameter
   context.get("partyId")            - Alternative syntax
===============================================================================================
*/

