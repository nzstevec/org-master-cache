package nz.govt.nzqa.orgmastercache.application.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.AddContactInput;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.PersonRelationship;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/contacts")
@Tag(name = "Contact", description = "Service about contacts")
public class ContactController {

    @PostMapping
    @Operation(
            summary = "Add a new contact",
            description = "Creates a new contact relationship and returns the created person relationship",
            security = @SecurityRequirement(name = "bearerAuth"))
    public PersonRelationship addContact(@RequestBody AddContactInput input) {
        var res = new PersonRelationship();
        res.personRelationshipMasterID(UUID.randomUUID().toString());
        return res;
    }

}
