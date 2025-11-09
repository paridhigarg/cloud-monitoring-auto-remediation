package com.paridhi.autoremediation;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;

import java.util.Map;

public class RestartInstanceHandler implements RequestHandler<Map<String,Object>, String> {

    @Override
    public String handleRequest(Map<String,Object> event, Context context) {
        String instanceId = extractInstanceId(event);
        if (instanceId == null) return "No instanceId found";

        try (Ec2Client ec2 = Ec2Client.builder().region(Region.AWS_GLOBAL).build()) {
            // Guardrail: ensure instance has ALLOW_TAG
            String allowTag = System.getenv("ALLOW_TAG");
            if (allowTag != null && !allowTag.isEmpty()) {
                boolean ok = hasTag(ec2, instanceId, allowTag);
                if (!ok) return "Denied: tag " + allowTag + " not present";
            }
            ec2.rebootInstances(RebootInstancesRequest.builder().instanceIds(instanceId).build());
        }
        return "Reboot requested for " + instanceId;
    }

    private String extractInstanceId(Map<String,Object> event) {
        // Expecting SNS notification with instanceId in message body, but be forgiving
        Object records = event.get("Records");
        if (records instanceof java.util.List<?> list && !list.isEmpty()) {
            Object rec0 = list.get(0);
            if (rec0 instanceof Map<?,?> m) {
                Object sns = m.get("Sns");
                if (sns instanceof Map<?,?> snsMap) {
                    Object msg = snsMap.get("Message");
                    if (msg != null) {
                        String s = msg.toString();
                        // naive parse
                        if (s.contains("i-")) {
                            int i = s.indexOf("i-");
                            int end = Math.min(s.length(), i+19);
                            return s.substring(i, end);
                        }
                    }
                }
            }
        }
        // fallback: direct payload {"instanceId":"i-123..."}
        Object instanceId = event.get("instanceId");
        return instanceId == null ? null : instanceId.toString();
    }

    private boolean hasTag(Ec2Client ec2, String instanceId, String tagKey) {
        DescribeInstancesResponse resp = ec2.describeInstances(DescribeInstancesRequest.builder()
                .instanceIds(instanceId).build());
        for (Reservation r : resp.reservations()) {
            for (Instance ins : r.instances()) {
                for (Tag t : ins.tags()) {
                    if (t.key().equals(tagKey)) return true;
                }
            }
        }
        return false;
    }
}
