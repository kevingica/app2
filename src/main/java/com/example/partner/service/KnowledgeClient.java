package com.example.partner.service;

import com.example.partner.dto.CreateRunbookRequest;
import com.example.partner.dto.CreateServiceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class KnowledgeClient {

    private final RestTemplate restTemplate;

    @Value("${knowledge.base}")
    private String knowledgeBase;

    public Map createService(CreateServiceRequest req) {
        String url = knowledgeBase + "/api/services";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateServiceRequest> r = new HttpEntity<>(req, headers);
        ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, r, Map.class);
        return resp.getBody();
    }

    public Map createRunbook(CreateRunbookRequest req) {
        String url = knowledgeBase + "/api/runbooks";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateRunbookRequest> r = new HttpEntity<>(req, headers);
        ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, r, Map.class);
        return resp.getBody();
    }

    // convenience method to GET services or runbooks if needed
    public Map[] listServices() {
        return restTemplate.getForObject(knowledgeBase + "/api/services", Map[].class);
    }

    public void deleteService(Long serviceId) {
        String url = knowledgeBase + "/api/services/" + serviceId;
        try {
            restTemplate.delete(url);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new ResponseStatusException(HttpStatus.valueOf(e.getRawStatusCode()), "Upstream error: " + e.getResponseBodyAsString(), e);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Cannot reach knowledge service", e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error calling knowledge service: " + e.getMessage(), e);
        }
    }

    public void deleteRunbook(Long runbookId) {
        String url = knowledgeBase + "/api/runbooks/" + runbookId;
        try {
            restTemplate.delete(url);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new ResponseStatusException(HttpStatus.valueOf(e.getRawStatusCode()), "Upstream error: " + e.getResponseBodyAsString(), e);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Cannot reach knowledge service", e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error calling knowledge service: " + e.getMessage(), e);
        }
    }
}
