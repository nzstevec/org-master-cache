package nz.govt.nzqa.orgmastercache.core;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.COPApproval;

public class PingService {

    public String message() {
        COPApproval copApproval = new COPApproval();
        String host = System.getenv().getOrDefault("REDIS_HOST", "localhost");
        int port = parsePort(System.getenv("REDIS_PORT"));
        RedisClient client = RedisClient.create("redis://" + host + ":" + port);

        try (StatefulRedisConnection<String, String> connection = client.connect()) {
            String value = connection.sync().get("mykey");
            return value != null ? value : "mykey not found";
        } catch (Exception e) {
            return "redis unavailable";
        } finally {
            client.shutdown();
        }
    }

    private int parsePort(String rawPort) {
        if (rawPort == null || rawPort.isBlank()) {
            return 6379;
        }
        try {
            return Integer.parseInt(rawPort);
        } catch (NumberFormatException ex) {
            return 6379;
        }
    }
}
