package kw.kng.prerequisites.setup.dto;

import lombok.Data;

@Data
public class DatabaseInfoDto {

    private boolean connected;

    private String databaseProductName;
    private String databaseProductVersion;

    private String driverName;
    private String driverVersion;

    private String errorMessage;
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   DTO returned by GET /api/prerequisites/system/database: whether the database is reachable, and the
 *   database / driver names and versions.
 *
 * FIELDS
 *   connected = true  -> product and driver fields are filled.
 *   connected = false -> errorMessage holds a SAFE, generic message ("Unable to connect to database.").
 *
 * SECURITY
 *   The real exception is deliberately not copied into errorMessage: JDBC errors can contain host
 *   names, user names or SQL that must not be shown to API callers.
 *
 * JSON NOTE
 *   For a boolean field named "connected", Lombok generates isConnected(); Jackson then writes the JSON
 *   property "connected".
 *
 * FILLED BY
 *   SystemInfoServiceImpl.getDatabaseInfo().
 */
