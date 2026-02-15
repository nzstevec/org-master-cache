# OpenAPI/Swagger Wiring Summary

1. Add Springdoc dependency to the API module (`application`):
   - `application/build.gradle`
   - `implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6'`

2. Configure exposed paths:
   - `application/src/main/resources/application.yml`
   - `springdoc.swagger-ui.path: /swagger-ui.html`
   - `springdoc.api-docs.path: /api-docs`
   - This exposes:
   - `/swagger-ui.html`
   - `/api-docs.yaml` (and `/api-docs` for JSON)

3. Define security scheme (if operations reference it):
   - `application/src/main/java/nz/govt/nzqa/orgmastercache/application/OrgMasterCacheApplication.java`
   - `@SecurityScheme(name = "bearerAuth", type = HTTP bearer, bearerFormat = "JWT")`

4. Annotate controllers/endpoints for useful docs:
   - `application/src/main/java/nz/govt/nzqa/orgmastercache/application/web/PingController.java`
   - `@Tag` on controller
   - `@Operation` on endpoint
   - `@Parameter` on header/query/path parameters
   - `@SecurityRequirement(name = "bearerAuth")` where needed

5. If Spring Security is added later, explicitly allow docs endpoints:
   - `/swagger-ui.html`
   - `/swagger-ui/**`
   - `/api-docs/**`
   - `/api-docs.yaml`

6. Verify:
   - Start the app, then open:
   - `http://localhost:<port>/swagger-ui.html`
   - `http://localhost:<port>/api-docs.yaml`
