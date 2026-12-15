package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint-i i vleresimit per aplikacionet klient (DDD 3.1.2).
 * GET /api/evaluate eshte i hapur pa login (common.auth), sepse vetem lexon.
 * Perdor vetem EvaluationService (shtresa business), kurre repository direkt.
 */
@RestController
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    /**
     * GET /api/evaluate?flagKey=new-checkout&environment=production&userId=u1&country=XK
     * -> 200 me variacionin dhe arsyen (RULE_MATCH, DEFAULT, FLAG_OFF ose ERROR); 400 kur mungon nje parameter.
     */
    @GetMapping("/api/evaluate")
    public EvaluationResponse evaluate(@Valid EvaluationRequest req) {
        return EvaluationResponse.from(
                evaluationService.evaluate(req.getFlagKey(), req.getEnvironment(), req.toContext()));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameters(BindException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "BAD_REQUEST",
                "message", "flagKey, environment and userId are required"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "BAD_REQUEST",
                "message", String.valueOf(e.getMessage())));
    }
}
