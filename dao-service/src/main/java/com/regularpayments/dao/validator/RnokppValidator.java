package com.regularpayments.dao.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class RnokppValidator {


    public boolean isValid(String rnokpp) {
        if (rnokpp == null || rnokpp.trim().isEmpty()) {
            log.warn("RNOKPP is null or empty");
            return false;
        }

        rnokpp = rnokpp.trim();

        if (!rnokpp.matches("\\d+")) {
            log.warn("RNOKPP contains non-digit characters: {}", rnokpp);
            return false;
        }

        if (rnokpp.length() != 10) {
            log.warn("RNOKPP has invalid length: {}", rnokpp.length());
            return false;
        }

        log.debug("RNOKPP is valid: {}", rnokpp);
        return true;
    }


    public void validate(String rnokpp) {
        if (!isValid(rnokpp)) {
            throw new IllegalArgumentException("Invalid RNOKPP: " + rnokpp);
        }
    }
}
