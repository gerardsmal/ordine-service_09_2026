package com.betacom.ord.rest;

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
import com.betacom.ord.dto.output.UtenteDTO;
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
        log.debug("setStatus : {}", id);
        try {
            ResponseEntity<ResponseDTO> response = restClient.patch()
                .uri(uriBuilder -> uriBuilder
                    .path("/rest/carello/user/setStatus")
                    .queryParam("id", id)
                    .build()
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve()
                .toEntity(ResponseDTO.class);

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return response.getBody();
            }
            throw new AcademyException("carello_service_error");
        } catch (HttpClientErrorException e) {
        	log.debug(e.getMessage());
        	ResponseDTO error = e.getResponseBodyAs(ResponseDTO.class);
            if (error != null && error.getMsg() != null) {
                throw new AcademyException(error.getMsg());
            }
            throw new AcademyException("veicolo_service_error");
        } catch (HttpServerErrorException e) {
            log.error("Errore veicolo-service", e);
            throw new AcademyException("veicolo_service_error");

        } catch (ResourceAccessException e) {
            log.error("Veicolo-service non disponibile", e);
            throw new AcademyException("veicolo_service_unavailable");
        }
    }
    
    public ResponseDTO unlock(LockReq req, Integer id) {
        log.debug("unlock: {}", id);
        try {
            ResponseEntity<ResponseDTO> response = restClient.patch()
                .uri(uriBuilder -> uriBuilder
                    .path("/rest/carello/user/unlock")
                    .queryParam("id", id)
                    .build()
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve()
                .toEntity(ResponseDTO.class);

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return response.getBody();
            }
            throw new AcademyException("carello_service_error");
        } catch (HttpClientErrorException e) {
        	log.debug(e.getMessage());
        	ResponseDTO error = e.getResponseBodyAs(ResponseDTO.class);
            if (error != null && error.getMsg() != null) {
                throw new AcademyException(error.getMsg());
            }
            throw new AcademyException("veicolo_service_error");
        } catch (HttpServerErrorException e) {
            log.error("Errore veicolo-service", e);
            throw new AcademyException("veicolo_service_error");

        } catch (ResourceAccessException e) {
            log.error("Veicolo-service non disponibile", e);
            throw new AcademyException("veicolo_service_unavailable");
        }
    }

    public CarelloDTO list() {

        try {
            ResponseEntity<CarelloDTO> response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/rest/carello/user/list")
                    .build()
                )
                .retrieve()
                .toEntity(CarelloDTO.class);
            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return response.getBody();
            }
            throw new AcademyException("carello_service_error");

        } catch (HttpClientErrorException e) {
        	log.debug("error {}" , e.getMessage());
        	
            ResponseDTO error = e.getResponseBodyAs(ResponseDTO.class);
            if (error != null && error.getMsg() != null) {
                throw new AcademyException(error.getMsg());
            }
            throw new AcademyException("carello_service_error");
        }
        
    }

}