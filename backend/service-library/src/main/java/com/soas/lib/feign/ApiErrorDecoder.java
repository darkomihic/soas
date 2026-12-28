package com.soas.lib.feign;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soas.util.exception.ApiException;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.InputStream;
import java.net.URI;
import org.springframework.http.HttpStatus;

public class ApiErrorDecoder implements ErrorDecoder {

    private final ObjectMapper mapper;

    public ApiErrorDecoder(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        HttpStatus status = HttpStatus.resolve(response.status());
        if (status == null || status.is5xxServerError() && status != HttpStatus.SERVICE_UNAVAILABLE) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
        }
        return new ApiException(status, readMessage(response, status));
    }

    private String readMessage(Response response, HttpStatus status) {
        if (response.body() != null) {
            try (InputStream in = response.body().asInputStream()) {
                JsonNode node = mapper.readTree(in);
                if (node != null && node.hasNonNull("message")) {
                    return node.get("message").asText();
                }
            } catch (Exception ignored) {
            }
        }
        String service = serviceName(response);
        if (status == HttpStatus.SERVICE_UNAVAILABLE) {
            return service + " is unavailable";
        }
        return service + " answered " + response.status() + " " + status.getReasonPhrase();
    }

    private String serviceName(Response response) {
        try {
            return URI.create(response.request().url()).getHost();
        } catch (Exception ex) {
            return "A downstream service";
        }
    }
}
