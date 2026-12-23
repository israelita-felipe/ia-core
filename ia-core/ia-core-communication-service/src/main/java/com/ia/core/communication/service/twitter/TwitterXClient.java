package com.ia.core.communication.service.twitter;

import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

/**
 * Cliente Feign da API do X (Twitter).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@FeignClient(name = "twitterXClient", url = "${twitter-x.api-url:https://api.twitter.com}")
public interface TwitterXClient {

    @PostMapping("/2/tweets")
    @Resilient(ResilienceProfile.EXTERNAL_API)
    Map<String, Object> createTweet(
            @RequestHeader("Authorization") String accessToken,
            @RequestBody TwitterXMessageRequest request);
}

record TwitterXMessageRequest(String text) {}
