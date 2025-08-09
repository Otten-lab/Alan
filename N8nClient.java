package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;

class N8nClient {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    static void postJson(String url, Object payload) throws Exception {
        if (url == null || url.isBlank()) return;
        String json = MAPPER.writeValueAsString(payload);

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost req = new HttpPost(url);
            req.setHeader("Content-Type", "application/json");
            req.setEntity(new StringEntity(json, "UTF-8"));

            try (CloseableHttpResponse resp = client.execute(req)) {
                int code = resp.getStatusLine().getStatusCode();
                String body = resp.getEntity() != null ? EntityUtils.toString(resp.getEntity()) : "";
                if (code >= 300) throw new RuntimeException("n8n HTTP " + code + ": " + body);
            }
        }
    }
}
