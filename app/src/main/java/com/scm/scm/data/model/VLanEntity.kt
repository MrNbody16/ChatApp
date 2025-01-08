package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date


@Entity(tableName = "vlan")
data class VLanEntity(
    @PrimaryKey @ColumnInfo(index = true)
    val vlanId: String,        // Hex of 6 digits
    var name: String,          // Random name
    var status: Boolean,        // "active" or "deactive"
    var lastConnection: Date,  // Last connection time
    var ipAddress: String,     // Random IP address
    var netmask: String,       // Random Netmask IP
    var gateway: String,       // Random Gateway IP
    var dns: String,           // Random DNS IP
    var activePeers: Int       // Random number of active peers
)


