package nz.govt.nzqa.orgmastercache.application.web;

import nz.govt.nzqa.orgmastercache.clientapi.PingResponse;
import nz.govt.nzqa.orgmastercache.core.PingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PingController {

    private final PingService pingService;

    public PingController(PingService pingService) {
        this.pingService = pingService;
    }

    @GetMapping("/ping")
    public PingResponse ping() {
        return new PingResponse(pingService.message());
    }
}
