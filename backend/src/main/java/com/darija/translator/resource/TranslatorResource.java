package com.darija.translator.resource;

import com.darija.translator.dto.TranslationRequest;
import com.darija.translator.dto.TranslationResponse;
import com.darija.translator.security.DarijaIdentityStore;
import com.darija.translator.service.DarijaTranslationService;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Jakarta REST resource exposing {@code POST /api/translate}.
 */
@Path("/translate")
@RequestScoped
@DeclareRoles(DarijaIdentityStore.ROLE_USER)
public class TranslatorResource {

    private DarijaTranslationService translationService;

    public TranslatorResource() {
    }

    @Inject
    public TranslatorResource(DarijaTranslationService translationService) {
        this.translationService = translationService;
    }

    /**
     * Translates English or French text into Moroccan Darija.
     *
     * @param request JSON payload containing {@code text} and optional {@code sourceLanguage}
     * @return {@code 200 OK} with {@link TranslationResponse}
     */
    @POST
    @RolesAllowed(DarijaIdentityStore.ROLE_USER)
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response translate(TranslationRequest request) {
        TranslationResponse response = translationService.translate(request);
        return Response.ok(response).build();
    }
}
