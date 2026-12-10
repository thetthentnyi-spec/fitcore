
package com.fitcore.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // HANDLE 400 BAD REQUEST
    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleIllegalArgument(
            IllegalArgumentException exception) {

        logger.warn("Invalid application request: {}",
                exception.getMessage());

        ModelAndView model = new ModelAndView("error/400");
        model.setStatus(HttpStatus.BAD_REQUEST);

        return model;
    }

    // HANDLE 404 PAGE NOT FOUND
    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handlePageNotFound(
            NoResourceFoundException exception) {

        logger.warn("Requested resource not found: {}",
                exception.getResourcePath());

        ModelAndView model = new ModelAndView("error/404");
        model.setStatus(HttpStatus.NOT_FOUND);

        return model;
    }

    // HANDLE HTTP STATUS EXCEPTIONS
    @ExceptionHandler(ResponseStatusException.class)
    public ModelAndView handleResponseStatus(
            ResponseStatusException exception) {

        int status = exception.getStatusCode().value();

        if (status == 404) {

            logger.warn("Requested record not found: {}",
                    exception.getReason());

            ModelAndView model = new ModelAndView("error/404");
            model.setStatus(HttpStatus.NOT_FOUND);

            return model;
        }

        if (status == 500) {

            logger.error("Internal server error", exception);

            ModelAndView model = new ModelAndView("error/500");
            model.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);

            return model;
        }

        // Preserve other HTTP errors, including 403.
        throw exception;
    }

    // HANDLE UNEXPECTED APPLICATION STATE ERRORS
    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView handleIllegalState(
            IllegalStateException exception) {

        logger.error("Unexpected application state", exception);

        ModelAndView model = new ModelAndView("error/500");
        model.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);

        return model;
    }
}
