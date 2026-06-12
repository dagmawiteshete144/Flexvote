package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Election {

    public static final String STATUS_UPCOMING = "UPCOMING";
    public static final String STATUS_ACTIVE   = "ACTIVE";
    public static final String STATUS_CLOSED   = "CLOSED";

    @DocumentId
    private String electionId;
    private String electionName;
    private String description;
    private Date   startDate;
    private Date   endDate;
    private String status;
    private boolean resultsPublished;
    @ServerTimestamp
    private Date createdAt;

    public Election() {}

    public Election(String electionName, String description, Date startDate, Date endDate) {
        this.electionName = electionName;
        this.description  = description;
        this.startDate    = startDate;
        this.endDate      = endDate;
        this.status       = STATUS_UPCOMING;
        this.resultsPublished = false;
    }

    public String  getElectionId()              { return electionId; }
    public void    setElectionId(String v)      { electionId = v; }
    public String  getElectionName()            { return electionName; }
    public void    setElectionName(String v)    { electionName = v; }
    public String  getDescription()             { return description; }
    public void    setDescription(String v)     { description = v; }
    public Date    getStartDate()               { return startDate; }
    public void    setStartDate(Date v)         { startDate = v; }
    public Date    getEndDate()                 { return endDate; }
    public void    setEndDate(Date v)           { endDate = v; }
    public String  getStatus()                  { return status; }
    public void    setStatus(String v)          { status = v; }
    public boolean isResultsPublished()         { return resultsPublished; }
    public void    setResultsPublished(boolean v){ resultsPublished = v; }
    public Date    getCreatedAt()               { return createdAt; }
    public void    setCreatedAt(Date v)         { createdAt = v; }

    public boolean isActive()   { return STATUS_ACTIVE.equals(status); }
    public boolean isClosed()   { return STATUS_CLOSED.equals(status); }
}
