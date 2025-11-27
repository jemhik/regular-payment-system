package com.regularpayments.dao.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class EdrpouValidator {

    public boolean isValid(String edrpou) {
        if (edrpou == null || edrpou.trim().isEmpty()) {
            log.warn("EDRPOU is null or empty");
            return false;
        }

        edrpou = edrpou.trim();

        if (!edrpou.matches("\\d+")) {
            log.warn("EDRPOU contains non-digit characters: {}", edrpou);
            return false;
        }

        if (edrpou.length() != 8) {
            log.warn("EDRPOU has invalid length: {}", edrpou.length());
            return false;
        }

        log.debug("EDRPOU is valid: {}", edrpou);
        return true;
    }


    public void validate(String edrpou) {
        if (!isValid(edrpou)) {
            throw new IllegalArgumentException("Invalid EDRPOU: " + edrpou);
        }
    }
}
