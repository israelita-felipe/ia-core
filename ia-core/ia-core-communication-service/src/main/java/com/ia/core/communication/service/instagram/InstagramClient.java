package com.ia.core.communication.service.instagram;

import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

/**
 * Cliente Feign da API do Instagram.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@FeignClient(name = "instagramClient", url = "${instagram.api-url:https://graph.facebook.com/v26.0}")
public interface InstagramClient {

    @PostMapping("/{igUserId}/media")
    @Resilient(ResilienceProfile.EXTERNAL_API)
    Map<String, Object> createContainer(
            @RequestHeader("Authorization") String accessToken,
            @RequestBody InstagramMediaRequest request,
            @org.springframework.web.bind.annotation.PathVariable String igUserId);

    @PostMapping("/{containerId}")
    @Resilient(ResilienceProfile.EXTERNAL_API)
    Map<String, Object> getMediaStatus(
            @RequestHeader("Authorization") String accessToken,
            @org.springframework.web.bind.annotation.PathVariable String containerId);

    @PostMapping("/{igUserId}/media_publish")
    @Resilient(ResilienceProfile.EXTERNAL_API)
    Map<String, Object> publishMedia(
            @RequestHeader("Authorization") String accessToken,
            @RequestBody InstagramPublishRequest request,
            @org.springframework.web.bind.annotation.PathVariable String igUserId);
}

record InstagramMediaRequest(String image_url, String caption) {}
record InstagramPublishRequest(String creation_id) {}
