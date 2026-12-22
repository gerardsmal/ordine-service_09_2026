package com.betacom.ord.rest;

import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.betacom.ord.dto.input.LockReq;
import com.betacom.ord.dto.output.CarelloDTO;
import com.betacom.ord.dto.output.ResponseDTO;
import com.betacom.ord.exceptions.AcademyException;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
public class CarelloClient {

    private final RestClient restClient;

    public CarelloClient(
            @Qualifier("gatewayRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }

    public ResponseDTO setStatus(LockReq req, Integer id) {
        return patch("/rest/carello/user/setStatus", req, id);
    }

    public ResponseDTO unlock(LockReq req, Integer id) {
        return patch("/rest/carello/user/unlock", req, id);
    }

    private ResponseDTO patch(String path, LockReq req, Integer id) {
        return execute(() -> restClient.patch()
                .uri(builder -> builder.path(path).queryParam("id", id).build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve()
                .toEntity(ResponseDTO.class));
    }

    public CarelloDTO list() {
        return execute(() -> restClient.get()
                .uri("/rest/carello/user/list")
                .retrieve()
                .toEntity(CarelloDTO.class));
    }
    /*
    * examine respose object
     */
    private <T> T execute(Supplier<ResponseEntity<T>> request) {
        try {
            ResponseEntity<T> response = request.get();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            throw new AcademyException("carello_service_error");
        } catch (HttpClientErrorException e) {
            ResponseDTO error = e.getResponseBodyAs(ResponseDTO.class);
            throw new AcademyException(error != null && error.getMsg() != null
                    ? error.getMsg() : "carello_service_error");
        } catch (HttpServerErrorException e) {
            log.error("Errore carello-service HTTP {}", e.getStatusCode());
            throw new AcademyException("carello_service_error");
        } catch (ResourceAccessException e) {
            log.error("Carello-service non disponibile");
            throw new AcademyException("carello_service_unavailable");
        }
    }
}
