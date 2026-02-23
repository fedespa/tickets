package com.ticket.app.shared.exception;

import com.ticket.app.modules.coupon.exception.CouponException;
import com.ticket.app.modules.coupon.exception.CouponNotValidException;
import com.ticket.app.modules.event.exceptions.EventException;
import com.ticket.app.modules.event.exceptions.EventNotFoundException;
import com.ticket.app.modules.event.exceptions.UnauthorizedEventException;
import com.ticket.app.modules.organizer.exceptions.AlreadyOrganizerException;
import com.ticket.app.modules.promotion.exceptions.PromotionCreationException;
import com.ticket.app.modules.refreshToken.exceptions.TokenInvalidException;
import com.ticket.app.modules.refreshToken.exceptions.TokenNotFoundException;
import com.ticket.app.modules.verificationToken.exceptions.VerificationTokenNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });

        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return buildError("El body es inválido o está mal formado", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsExceptions(
            BadCredentialsException ex
    ) {
        return buildError("Credenciales inválidas", HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParams(MissingServletRequestParameterException ex) {
        String paramName = ex.getParameterName();

        return buildError("El parámetro " + paramName + " es obligatorio.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(VerificationTokenNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleVerificationTokenNotFoundException(VerificationTokenNotFoundException ex) {
        return buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AlreadyOrganizerException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyOrganizerException(
            AlreadyOrganizerException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TokenNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTokenNotFoundException(
            TokenNotFoundException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TokenInvalidException.class)
    public ResponseEntity<ErrorResponse> handleTokenInvalidException(
            TokenInvalidException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(UnauthorizedEventException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedEventException(
            UnauthorizedEventException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEventNotFoundException(
            EventNotFoundException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EventException.class)
    public ResponseEntity<ErrorResponse> handleEventException(
            EventException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CouponNotValidException.class)
    public ResponseEntity<ErrorResponse> handleCouponNotValidException(
            CouponNotValidException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PromotionCreationException.class)
    public ResponseEntity<ErrorResponse> handlePromotionCreationException(
            PromotionCreationException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CouponException.class)
    public ResponseEntity<ErrorResponse> handleCouponException(
            CouponException ex
    ){
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipartException(
            MultipartException ex
    ){
        return buildError("No se envió la información en el formato correcto. ", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupportedException(
            HttpMediaTypeNotSupportedException ex
    ){
        System.out.println(ex);
        return buildError("Media Type no soportada", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {

        System.err.println(ex);
        System.err.println(ex.getMessage());

        return buildError("Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorResponse> buildError(
            String message,
            HttpStatus status
    ){
        ErrorResponse error = new ErrorResponse(
                message,
                status.value()
        );

        return ResponseEntity.status(status).body(error);
    }


}
