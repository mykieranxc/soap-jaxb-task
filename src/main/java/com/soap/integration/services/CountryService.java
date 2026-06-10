package com.soap.integration.services;

import com.soap.integration.client.CountryClient;
import com.soap.integration.entities.Country;
import com.soap.integration.entities.Language;
import com.soap.integration.repos.CountryRepo;
import com.soap.integration.wsdl.TCountryInfo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CountryService {

    private final CountryClient soapClient;
    private final CountryRepo countryRepo;

    @Transactional
    public Country processCountrySynchronization(String rawName) {

        String formattedName = convertToSentenceCase(rawName);
        log.info("Processing country sync for: {}", formattedName);

        String isoCode = soapClient.fetchIsoCode(formattedName);

        if (isoCode == null || isoCode.isBlank() || "UNKNOWN".equalsIgnoreCase(isoCode)) {
            throw new IllegalArgumentException("Invalid ISO code for country: " + formattedName);
        }

        return countryRepo.findByIsoCode(isoCode).orElseGet(() -> {

            TCountryInfo soapData =
                    soapClient.fetchFullCountryInfo(isoCode).getFullCountryInfoResult();

            if (soapData == null) {
                throw new IllegalStateException("SOAP returned empty country data for ISO: " + isoCode);
            }

            List<Language> languages =
                    soapData.getLanguages() == null
                            ? List.of()
                            : soapData.getLanguages().getTLanguage().stream()
                            .map(lang -> new Language(
                                    null,
                                    lang.getSISOCode(),
                                    lang.getSName()
                            ))
                            .collect(Collectors.toList());

            Country entity = Country.builder()
                    .name(soapData.getSName())
                    .isoCode(soapData.getSISOCode())
                    .capital(soapData.getSCapitalCity())
                    .currencyIsoCode(soapData.getSCurrencyISOCode())
                    .flagUrl(soapData.getSCountryFlag())
                    .languages(languages)
                    .build();

            return countryRepo.save(entity);
        });
    }

    public String convertToSentenceCase(String input) {
        if (input == null || input.isBlank()) return input;
        String trimmed = input.trim();
        return trimmed.substring(0, 1).toUpperCase()
                + trimmed.substring(1).toLowerCase();
    }

    public List<Country> getAllCountries() {
        return countryRepo.findAll();
    }

    public Country getCountryById(Long id) {
        return countryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Country not found: " + id));
    }

    public void deleteCountry(Long id) {
        countryRepo.deleteById(id);
    }

    public Country updateCountry(Long id, Country updatedData) {
        Country record = getCountryById(id);

        record.setName(updatedData.getName());
        record.setCapital(updatedData.getCapital());
        record.setIsoCode(updatedData.getIsoCode());
        record.setCurrencyIsoCode(updatedData.getCurrencyIsoCode());

        return countryRepo.save(record);
    }
}