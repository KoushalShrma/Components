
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


def existingParty = ec.entity.find("party.Party")
        .condition("partyId", partyId)
        .one()

if (existingParty == null) {
    ec.message.addError("Party with ID '${partyId}' does not exist. Please create a Party first before creating a Person.")
    return
}

def existingPerson = ec.entity.find("party.Person")
        .condition("partyId", partyId)
        .one()

if (existingPerson != null) {
    ec.message.addError("A Person already exists for Party ID '${partyId}'. Cannot create duplicate Person.")
    return
}


def existingPartyGroup = ec.entity.find("party.PartyGroup")
        .condition("partyId", partyId)
        .one()

if (existingPartyGroup != null) {
    ec.message.addError("A Party Group already exists for Party ID '${partyId}'. Cannot create duplicate Party Group.")
    return
}

def person = ec.entity.makeValue("party.Person")

person.setFields(context, true, null, null)


person.create()

responseMessage = "Person ${firstName} ${lastName} created successfully Koushal!"