package nz.govt.nzqa.orgmastercache.application.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import nz.govt.nzqa.orgmastercache.clientapi.PingResponse;
import nz.govt.nzqa.orgmastercache.core.PingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Ping", description = "Service health and liveness endpoints")
public class PingController {

    private final PingService pingService;

    public PingController(PingService pingService) {
        this.pingService = pingService;
    }

    @GetMapping("/ping")
    @Operation(
            summary = "Ping the service",
            description = "Returns a simple liveness response from Org Master Cache",
            security = @SecurityRequirement(name = "bearerAuth"))
    public PingResponse ping(
            @Parameter(description = "Optional request identifier for tracing")
            @RequestHeader(value = "X-Request-Id", required = false)
            String requestId) {
        return new PingResponse(pingService.message());
    }
}
