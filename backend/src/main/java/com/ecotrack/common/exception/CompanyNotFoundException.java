package com.ecotrack.common.exception;

public class CompanyNotFoundException extends RuntimeException {

    public CompanyNotFoundException(Integer companyId) {
        super("Aucune entreprise trouvee avec l'identifiant " + companyId);
    }
}
