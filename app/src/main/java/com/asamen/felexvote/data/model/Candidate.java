package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;

public class Candidate {

    @DocumentId
    private String candidateId;
    private String electionId;   // which election this candidate belongs to
    private String candidateName;
    private String partyId;
    private String partyName;
    private String regionId;
    private String regionName;
    private String photoUrl;
    private String bio;
    private int    voteCount;

    public Candidate() {}

    public Candidate(String candidateName, String partyId, String partyName,
                     String regionId, String regionName, String bio) {
        this.candidateName = candidateName;
        this.partyId       = partyId;
        this.partyName     = partyName;
        this.regionId      = regionId;
        this.regionName    = regionName;
        this.bio           = bio;
        this.voteCount     = 0;
    }

    public String getCandidateId()           { return candidateId; }
    public void   setCandidateId(String v)   { candidateId = v; }
    public String getElectionId()            { return electionId; }
    public void   setElectionId(String v)    { electionId = v; }
    public String getCandidateName()         { return candidateName; }
    public void   setCandidateName(String v) { candidateName = v; }
    public String getPartyId()               { return partyId; }
    public void   setPartyId(String v)       { partyId = v; }
    public String getPartyName()             { return partyName; }
    public void   setPartyName(String v)     { partyName = v; }
    public String getRegionId()              { return regionId; }
    public void   setRegionId(String v)      { regionId = v; }
    public String getRegionName()            { return regionName; }
    public void   setRegionName(String v)    { regionName = v; }
    public String getPhotoUrl()              { return photoUrl; }
    public void   setPhotoUrl(String v)      { photoUrl = v; }
    public String getBio()                   { return bio; }
    public void   setBio(String v)           { bio = v; }
    public int    getVoteCount()             { return voteCount; }
    public void   setVoteCount(int v)        { voteCount = v; }
}
