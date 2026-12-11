package com.saintstream.controller;

import com.saintstream.dto.ApiResponse;
import com.saintstream.dto.ProfileData;
import com.saintstream.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Users")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "Profil və aktiv abunəlik",
            description = "Aktiv abunəlik yoxdursa **subscription: null** qaytarılır.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "Abunəliklə", value = """
                                    {"success":true,"data":{
                                     "user":{"id":1,"username":"aysel","email":"aysel@test.com",
                                             "created_at":"2026-12-11T10:00:00"},
                                     "subscription":{"id":1,"billing_cycle":"monthly","is_trial":false,
                                       "status":"active","started_at":"2026-12-11T10:00:00",
                                       "expires_at":"2027-01-10T10:00:00",
                                       "plan":{"id":2,"name":"Standard","price":12.99}}}}"""),
                            @ExampleObject(name = "Abunəliksiz", value = """
                                    {"success":true,"data":{
                                     "user":{"id":3,"username":"leyla","email":"leyla@test.com",
                                             "created_at":"2026-12-11T10:00:00"},
                                     "subscription":null}}""")
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token yoxdur",
                    content = @Content(mediaType = "application/json", examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"Token is required\"}")))
    })
    @GetMapping("/api/users/profile")
    public ApiResponse<ProfileData> profile(
            @Parameter(hidden = true) @RequestAttribute("userId") int userId) {
        return ApiResponse.ok(profileService.getProfile(userId));
    }
}
