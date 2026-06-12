package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Anonymous vote record — intentionally has NO userId field.
 * Voter participation tracking is stored separately in voter_participations/{userId}.
 */
public class Vote {

    @DocumentId
    private String voteId;
    private String candidateId;
    private String electionId;
    @ServerTimestamp
    private Date timestamp;

    public Vote() {}

    public Vote(String candidateId, String electionId) {
        this.candidateId = candidateId;
        this.electionId  = electionId;
    }

    public String getVoteId()             { return voteId; }
    public void   setVoteId(String v)     { voteId = v; }
    public String getCandidateId()        { return candidateId; }
    public void   setCandidateId(String v){ candidateId = v; }
    public String getElectionId()         { return electionId; }
    public void   setElectionId(String v) { electionId = v; }
    public Date   getTimestamp()          { return timestamp; }
    public void   setTimestamp(Date v)    { timestamp = v; }
}
