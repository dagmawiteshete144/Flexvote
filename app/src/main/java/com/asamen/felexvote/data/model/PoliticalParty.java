package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;

public class PoliticalParty {

    @DocumentId
    private String partyId;
    private String partyName;
    private String abbreviation;
    private String description;
    private String symbolUrl;
    private String regionId;

    public PoliticalParty() {}

    public PoliticalParty(String partyName, String abbreviation,
                          String description, String regionId) {
        this.partyName    = partyName;
        this.abbreviation = abbreviation;
        this.description  = description;
        this.regionId     = regionId;
    }

    public String getPartyId()           { return partyId; }
    public void   setPartyId(String v)   { partyId = v; }
    public String getPartyName()         { return partyName; }
    public void   setPartyName(String v) { partyName = v; }
    public String getAbbreviation()          { return abbreviation; }
    public void   setAbbreviation(String v)  { abbreviation = v; }
    public String getDescription()       { return description; }
    public void   setDescription(String v){ description = v; }
    public String getSymbolUrl()         { return symbolUrl; }
    public void   setSymbolUrl(String v) { symbolUrl = v; }
    public String getRegionId()          { return regionId; }
    public void   setRegionId(String v)  { regionId = v; }
}
