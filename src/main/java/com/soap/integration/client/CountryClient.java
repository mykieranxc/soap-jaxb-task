package com.soap.integration.client;

import com.soap.integration.wsdl.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;


@Component
@Slf4j
public class CountryClient {

    private final WebServiceTemplate webServiceTemplate;

    private static final String SOAP_URI =
            "http://webservices.oorsprong.org/websamples.countryinfo/CountryInfoService.wso";

    public CountryClient(WebServiceTemplate webServiceTemplate) {
        this.webServiceTemplate = webServiceTemplate;
    }

    @CircuitBreaker(name = "soapCB", fallbackMethod = "isoFallback")
    @Retry(name = "soapRetry")
    public String fetchIsoCode(String countryName) {

        CountryISOCode request = new CountryISOCode();
        request.setSCountryName(countryName);

        CountryISOCodeResponse response =
                (CountryISOCodeResponse) webServiceTemplate
                        .marshalSendAndReceive(SOAP_URI, request);

        return response.getCountryISOCodeResult();
    }

    @CircuitBreaker(name = "soapCB", fallbackMethod = "fullFallback")
    public FullCountryInfoResponse fetchFullCountryInfo(String isoCode) {

        FullCountryInfo request = new FullCountryInfo();
        request.setSCountryISOCode(isoCode);

        return (FullCountryInfoResponse) webServiceTemplate
                .marshalSendAndReceive(SOAP_URI, request);
    }

    public String isoFallback(String countryName, Throwable t) {
        log.error("ISO fallback triggered: {}", t.getMessage());
        return "UNKNOWN";
    }

    public FullCountryInfoResponse fullFallback(String isoCode, Throwable t) {
        log.error("Full info fallback triggered: {}", t.getMessage());

        FullCountryInfoResponse fallback = new FullCountryInfoResponse();
        fallback.setFullCountryInfoResult(new TCountryInfo());
        return fallback;
    }
}
