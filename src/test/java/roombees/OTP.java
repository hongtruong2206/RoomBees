package roombees;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OTP {

    private static final String BASE_API = "https://api.mail.tm";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .callTimeout(Duration.ofSeconds(20))
            .connectTimeout(Duration.ofSeconds(10))
            .readTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper();

    public static class MailAccount {
        public String address;
        public String token;
        public MailAccount() {}
    }

    public static MailAccount loginMailTm(String email, String password) throws IOException {
        String jsonBody = "{\"address\":\"" + email + "\",\"password\":\"" + password + "\"}";
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(BASE_API + "/token")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Đăng nhập mail thất bại.");
            }

            String responseBody = response.body().string();
            String token = mapper.readTree(responseBody).get("token").asText();

            MailAccount account = new MailAccount();
            account.address = email;
            account.token = token;
            return account;
        }
    }

    public static String getVerificationCode(MailAccount account, int timeoutSec) throws Exception {
        for (int i = 0; i < timeoutSec; i++) {
            System.out.println("Kiểm tra email lần: " + (i + 1));

            Request request = new Request.Builder()
                    .url(BASE_API + "/messages")
                    .header("Authorization", "Bearer " + account.token)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                JsonNode messages = mapper.readTree(response.body().string()).get("hydra:member");

                if (messages.size() > 0) {
                    String messageId = messages.get(0).get("id").asText();

                    Request msgReq = new Request.Builder()
                            .url(BASE_API + "/messages/" + messageId)
                            .header("Authorization", "Bearer " + account.token)
                            .build();

                    try (Response msgResp = client.newCall(msgReq).execute()) {
                        String body = mapper.readTree(msgResp.body().string()).get("text").asText();

                        Pattern otpPattern = Pattern.compile("\\b\\d{6}\\b");
                        Matcher matcher = otpPattern.matcher(body);
                        if (matcher.find()) {
                            return matcher.group();
                        } else {
                            throw new RuntimeException("Không tìm thấy mã OTP trong email.");
                        }
                    }
                }
            }

            Thread.sleep(1000); // Chờ 1 giây rồi thử lại
        }

        throw new RuntimeException("Không nhận được mã OTP trong " + timeoutSec + " giây.");
    }
}
