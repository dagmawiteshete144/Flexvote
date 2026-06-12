package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class User {

    public static final String ROLE_VOTER   = "VOTER";
    public static final String ROLE_ADMIN   = "ADMIN";
    public static final String ROLE_OFFICER = "OFFICER";

    public static final String STATUS_PENDING  = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    @DocumentId
    private String userId;
    private String fullName;
    private String nationalId;
    private String phone;
    private String email;
    private String regionId;
    private String regionName;
    private String role;
    private String status;
    @ServerTimestamp
    private Date createdAt;

    // Required empty constructor for Firestore
    public User() {}

    public User(String fullName, String nationalId, String phone, String email,
                String regionId, String regionName, String role) {
        this.fullName   = fullName;
        this.nationalId = nationalId;
        this.phone      = phone;
        this.email      = email;
        this.regionId   = regionId;
        this.regionName = regionName;
        this.role       = role;
        this.status     = STATUS_PENDING;
    }

    // Getters & Setters
    public String getUserId()              { return userId; }
    public void   setUserId(String v)      { userId = v; }
    public String getFullName()            { return fullName; }
    public void   setFullName(String v)    { fullName = v; }
    public String getNationalId()          { return nationalId; }
    public void   setNationalId(String v)  { nationalId = v; }
    public String getPhone()               { return phone; }
    public void   setPhone(String v)       { phone = v; }
    public String getEmail()               { return email; }
    public void   setEmail(String v)       { email = v; }
    public String getRegionId()            { return regionId; }
    public void   setRegionId(String v)    { regionId = v; }
    public String getRegionName()          { return regionName; }
    public void   setRegionName(String v)  { regionName = v; }
    public String getRole()                { return role; }
    public void   setRole(String v)        { role = v; }
    public String getStatus()              { return status; }
    public void   setStatus(String v)      { status = v; }
    public Date   getCreatedAt()           { return createdAt; }
    public void   setCreatedAt(Date v)     { createdAt = v; }

    public boolean isApproved() { return STATUS_APPROVED.equals(status); }
    public boolean isAdmin()    { return ROLE_ADMIN.equals(role); }
    public boolean isOfficer()  { return ROLE_OFFICER.equals(role); }
    public boolean isVoter()    { return ROLE_VOTER.equals(role); }
}
