package kw.kng.prerequisites.setup.dto;

import lombok.Data;

@Data
public class ApplicationInfoDto {

    private String applicationName;
    private String activeProfiles;
    private String serverPort;
    private String processId;
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Data Transfer Object (DTO) returned by GET /api/prerequisites/system/application:
 *   application name, active profiles, server port and operating-system process id.
 *
 * WHAT A DTO IS
 *   A plain class that only carries data between layers (here: service -> REST -> JSON). It has no
 *   business logic. Jackson turns its getters into JSON fields:
 *       { "applicationName": "lrm-itehs-4xx-rest-v1", "activeProfiles": "dev",
 *         "serverPort": "9094", "processId": "12345" }
 *
 * LOMBOK
 *   @Data generates getters, setters, equals, hashCode and toString at compile time, so the source
 *   stays short. The project must have Lombok and annotation processing enabled.
 *
 * FILLED BY
 *   SystemInfoServiceImpl.getApplicationInfo().
 */
