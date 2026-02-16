package nz.govt.nzqa.orgmastercache.application.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.AddContactInput;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.Organisation;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.PersonRelationship;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/organizations")
@Tag(name = "Organization", description = "Service about Organizations")
public class OrganizationController {

    @GetMapping
    @Operation(
            summary = "Get Organization details",
            description = "Get OrganizationDetails details by id",
            security = @SecurityRequirement(name = "bearerAuth"))
    public Organisation getOrganizationDetails(
            @Parameter(description = "The identity of the org to get detailed info.")
            @RequestParam(name = "organizationId") String organizationId
    ) {
        var res = new Organisation();
        res.setOrganisationMasterID(organizationId);
        res.country("New Zealand");
        return res;
    }

}
