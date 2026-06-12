package com.asamen.felexvote.data.model;

import com.google.firebase.firestore.DocumentId;

public class Region {

    @DocumentId
    private String regionId;
    private String regionName;

    public Region() {}

    public Region(String regionId, String regionName) {
        this.regionId   = regionId;
        this.regionName = regionName;
    }

    public String getRegionId()           { return regionId; }
    public void   setRegionId(String v)   { regionId = v; }
    public String getRegionName()         { return regionName; }
    public void   setRegionName(String v) { regionName = v; }
}
