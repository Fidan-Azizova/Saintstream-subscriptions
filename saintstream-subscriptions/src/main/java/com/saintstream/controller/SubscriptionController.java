package com.saintstream.controller;

import com.saintstream.dto.*;
import com.saintstream.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Swagger-in ApiResponse annotasiyası bizim ApiResponse ilə eyni adlıdır,
// ona görə tam adı ilə yazılıb.
@RestController
@RequestMapping("/api/subscriptions")
@Tag(name = "Subscriptions")
public class SubscriptionController {

    private static final String JSON = "application/json";
    private static final String E401 = "{\"success\":false,\"message\":\"Token is required\"}";

    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @Operation(summary = "Bütün planlar və xüsusiyyətləri")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(value = """
                            {"success":true,"data":[{"id":2,"name":"Standard",
                             "description":"More content and HD streaming for two screens",
                             "price":12.99,"is_popular":true,"billing_cycle":"monthly",
                             "features":[
                               {"feature_name":"Price","feature_value":"$12.99/month","order_number":1},
                               {"feature_name":"HDR","feature_value":"Yes","order_number":6}]}]}"""))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Yanlış billing",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"billingCycle must be 'monthly' or 'yearly'\"}")))
    })
    @GetMapping("/plans")
    public ApiResponse<List<PlanDto>> plans(
            @Parameter(description = "Göndərilməsə monthly",
                    schema = @Schema(allowableValues = {"monthly", "yearly"}, defaultValue = "monthly"))
            @RequestParam(required = false) String billing) {
        return ApiResponse.ok(service.getPlans(billing));
    }

    @Operation(summary = "Plan seçib abunə olmaq", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Abunəlik aktivləşdi",
                    useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validasiya xətası",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"planId is required\"}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token yoxdur",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(value = E401))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plan tapılmadı",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"Plan not found\"}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Artıq abunəlik var",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"You already have an active subscription\"}")))
    })
    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<SubscriptionDto>> subscribe(
            @Parameter(hidden = true) @RequestAttribute("userId") int userId,
            @RequestBody SubscribeRequest request) {
        SubscriptionDto created = service.subscribe(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Subscription activated successfully", created));
    }

    @Operation(summary = "Mənim aktiv abunəliyim",
            description = "Aktiv abunəlik yoxdursa 404 qaytarılır. (Profil endpointində isə subscription: null olur.)",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OK",
                    useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token yoxdur",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(value = E401))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Abunəlik yoxdur",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"No active subscription\"}")))
    })
    @GetMapping("/my")
    public ApiResponse<MySubscriptionDto> my(
            @Parameter(hidden = true) @RequestAttribute("userId") int userId) {
        return ApiResponse.ok(service.getMySubscription(userId));
    }

    @Operation(summary = "Abunəliyi ləğv etmək", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ləğv edildi",
                    useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token yoxdur",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(value = E401))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Abunəlik yoxdur",
                    content = @Content(mediaType = JSON, examples = @ExampleObject(
                            value = "{\"success\":false,\"message\":\"No active subscription\"}")))
    })
    @DeleteMapping("/cancel")
    public ApiResponse<Void> cancel(
            @Parameter(hidden = true) @RequestAttribute("userId") int userId) {
        service.cancel(userId);
        return ApiResponse.ok("Subscription cancelled successfully", null);
    }
}
