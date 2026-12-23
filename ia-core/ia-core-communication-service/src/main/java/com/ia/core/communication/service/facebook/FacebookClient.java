package com.ia.core.communication.service.facebook;

import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

/**
 * Cliente Feign da API do Facebook.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@FeignClient(name = "facebookClient", url = "${facebook.api-url:https://graph.facebook.com/v26.0}")
public interface FacebookClient {

    @PostMapping("/{pageId}/feed")
    @Resilient(ResilienceProfile.EXTERNAL_API)
    Map<String, Object> publishPost(
            @RequestHeader("Authorization") String accessToken,
            @RequestBody FacebookMessageRequest request,
            @org.springframework.web.bind.annotation.PathVariable String pageId);
}

record FacebookMessageRequest(String message) {}
