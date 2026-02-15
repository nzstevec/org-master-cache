package nz.govt.nzqa.orgmastercache.lambda;

import java.util.List;
import java.util.Map;

public class CachingQueueEventHandler {

    @SuppressWarnings("unchecked")
    public Void handleRequest(Map<String, Object> event) {
        Object recordsObject = event.get("Records");
        if (!(recordsObject instanceof List<?> records)) {
            System.out.println("No SQS Records found in event payload.");
            return null;
        }

        for (Object recordObject : records) {
            if (!(recordObject instanceof Map<?, ?> record)) {
                continue;
            }
            Object messageId = record.get("messageId");
            Object body = record.get("body");
            System.out.println("Received messageId=" + messageId + ", body=" + body);
            // TODO: invoke your caching update logic here.
        }
        return null;
    }
}
