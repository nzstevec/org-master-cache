package nz.govt.nzqa.orgmastercache.core;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import nz.govt.nzqa.orgmastercache.canonicalmodels.model.COPApproval;

public class PingService {

    private final String redisHost;
    private final int redisPort;

    public PingService() {
        this(System.getenv().getOrDefault("REDIS_HOST", "localhost"), parsePortStatic(System.getenv("REDIS_PORT")));
    }

    public PingService(String redisHost, int redisPort) {
        this.redisHost = (redisHost == null || redisHost.isBlank()) ? "localhost" : redisHost;
        this.redisPort = redisPort > 0 ? redisPort : 6379;
    }

    public String message() {
        COPApproval copApproval = new COPApproval();
        RedisClient client = RedisClient.create("redis://" + redisHost + ":" + redisPort);

        try (StatefulRedisConnection<String, String> connection = client.connect()) {
            String value = connection.sync().get("mykey");
            return value != null ? value : "mykey not found";
        } catch (Exception e) {
            return "redis unavailable";
        } finally {
            client.shutdown();
        }
    }

    private static int parsePortStatic(String rawPort) {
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
