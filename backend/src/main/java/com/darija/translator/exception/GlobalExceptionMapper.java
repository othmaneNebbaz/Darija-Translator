package com.darija.translator.exception;

import com.darija.translator.dto.ErrorResponse;
import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps validation, JSON parsing, upstream Gemini, and unexpected exceptions
 * to structured JSON {@link ErrorResponse} payloads.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof IllegalArgumentException
                || exception instanceof BadRequestException
                || exception instanceof JsonbException
                || exception instanceof ProcessingException) {
            return buildResponse(
                    Response.Status.BAD_REQUEST,
                    "Bad Request",
                    safeMessage(exception, "Invalid translation request payload."));
        }

        if (exception instanceof WebApplicationException webEx) {
            int statusCode = webEx.getResponse().getStatus();
            Response.Status status = Response.Status.fromStatusCode(statusCode);
            String reason = status != null ? status.getReasonPhrase() : "HTTP Error";
            return Response.status(statusCode)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse(statusCode, reason, safeMessage(webEx, reason)))
                    .build();
        }

        if (exception instanceof IllegalStateException) {
            String message = safeMessage(exception, "Upstream translation service error.");
            Response.Status status = message.contains("GEMINI_API_KEY")
                    ? Response.Status.INTERNAL_SERVER_ERROR
                    : Response.Status.BAD_GATEWAY;
            return buildResponse(status, status.getReasonPhrase(), message);
        }

        return buildResponse(
                Response.Status.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                safeMessage(exception, "An unexpected error occurred."));
    }

    private Response buildResponse(Response.Status status, String error, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(status.getStatusCode(), error, message))
                .build();
    }

    private String safeMessage(Throwable throwable, String fallback) {
        String message = throwable.getMessage();
        return (message == null || message.isBlank()) ? fallback : message;
    }
}
