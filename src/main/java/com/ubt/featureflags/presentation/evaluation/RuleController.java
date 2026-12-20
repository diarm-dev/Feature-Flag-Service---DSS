package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.InvalidRuleException;
import com.ubt.featureflags.business.evaluation.RuleService;
import com.ubt.featureflags.common.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint-et e administratorit per rregullat, rollout-in dhe segmentet (DDD 3.1.2).
 * Leximi (GET) eshte i hapur; ndryshimet kerkojne rolin ADMIN (common.auth) dhe aktori merret nga CurrentUser.
 * Perdor vetem RuleService (shtresa business), kurre repository direkt.
 */
@RestController
public class RuleController {

    private final RuleService ruleService;
    private final CurrentUser currentUser;

    public RuleController(RuleService ruleService, CurrentUser currentUser) {
        this.ruleService = ruleService;
        this.currentUser = currentUser;
    }

    /** GET /flags/{key}/environments/{env}/rules -> rregullat sipas prioritetit (leximi eshte i hapur). */
    @GetMapping("/flags/{key}/environments/{env}/rules")
    public List<RuleResponse> getRules(@PathVariable("key") String flagKey, @PathVariable("env") String env) {
        return ruleService.getRules(flagKey, env).stream().map(RuleResponse::from).toList();
    }

    /** GET /segments -> te gjitha segmentet. */
    @GetMapping("/segments")
    public List<SegmentResponse> getSegments() {
        return ruleService.getSegments().stream().map(SegmentResponse::from).toList();
    }

    /** POST /flags/{key}/environments/{env}/rules -> 201 me rregullen e re. */
    @PostMapping("/flags/{key}/environments/{env}/rules")
    @ResponseStatus(HttpStatus.CREATED)
    public RuleResponse addRule(@PathVariable("key") String flagKey, @PathVariable("env") String env,
                                @Valid @RequestBody RuleRequest req) {
        return RuleResponse.from(ruleService.addRule(flagKey, env, req.getType(), req.getPriority(),
                req.getVariationKey(), req.toParams(), currentUser.getActor()));
    }

    /** PUT /flags/{key}/environments/{env}/rollout {"percentage": 50} -> 200 me rregullen e ndryshuar. */
    @PutMapping("/flags/{key}/environments/{env}/rollout")
    public RuleResponse changeRollout(@PathVariable("key") String flagKey, @PathVariable("env") String env,
                                      @Valid @RequestBody RolloutRequest req) {
        return RuleResponse.from(ruleService.changeRollout(flagKey, env, req.getPercentage(),
                currentUser.getActor()));
    }

    /** POST /rules/{id}/activate -> 200. */
    @PostMapping("/rules/{id}/activate")
    public RuleResponse activateRule(@PathVariable("id") Long ruleId) {
        return RuleResponse.from(ruleService.activateRule(ruleId, currentUser.getActor()));
    }

    /** POST /rules/{id}/deactivate -> 200. */
    @PostMapping("/rules/{id}/deactivate")
    public RuleResponse deactivateRule(@PathVariable("id") Long ruleId) {
        return RuleResponse.from(ruleService.deactivateRule(ruleId, currentUser.getActor()));
    }

    /** POST /segments -> 201 me segmentin e ri. */
    @PostMapping("/segments")
    @ResponseStatus(HttpStatus.CREATED)
    public SegmentResponse createSegment(@Valid @RequestBody SegmentRequest req) {
        return SegmentResponse.from(ruleService.createSegment(req.getKey(), req.getName(), req.getAttribute(),
                req.getOperator(), req.getValues(), currentUser.getActor()));
    }

    /** 404 kur rregulla ose segmenti nuk gjenden, 409 kur gjendja nuk e lejon, perndryshe 400. */
    @ExceptionHandler(InvalidRuleException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRule(InvalidRuleException e) {
        return error(statusOf(e.getReason()), e.getReason(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleInvalidBody(MethodArgumentNotValidException e) {
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "The request body is not valid");
    }

    private static HttpStatus statusOf(String reason) {
        switch (reason) {
            case InvalidRuleException.RULE_NOT_FOUND:
            case InvalidRuleException.SEGMENT_NOT_FOUND:
            case InvalidRuleException.NO_PERCENTAGE_RULE:
                return HttpStatus.NOT_FOUND;
            case InvalidRuleException.FLAG_ARCHIVED:
            case InvalidRuleException.RULE_ALREADY_ACTIVE:
            case InvalidRuleException.RULE_ALREADY_INACTIVE:
            case InvalidRuleException.SEGMENT_EXISTS:
                return HttpStatus.CONFLICT;
            default:
                return HttpStatus.BAD_REQUEST;
        }
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(Map.of("error", error, "message", String.valueOf(message)));
    }
}
