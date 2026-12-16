package com.ubt.featureflags.business.evaluation;

import java.util.List;

/**
 * Grup i riperdorshem perdoruesish, p.sh. "Perdoruesit nga Kosova": country IN (XK).
 * Kushti perbehet nga atributi i perdoruesit, operatori dhe vlerat (modeli konceptual).
 * Nje segment mund te perdoret nga shume rregulla dhe ne shume ambiente.
 */
public class Segment {

    private final String key;
    private final String name;
    private final String attribute;
    private final Operator operator;
    private final List<String> values;

    public Segment(String key, String name, String attribute, Operator operator, List<String> values) {
        if (key == null || key.isBlank() || attribute == null || attribute.isBlank() || operator == null) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE,
                    "Segment key, attribute and operator must not be empty");
        }
        if (values == null || values.isEmpty()) {
            throw new InvalidRuleException(InvalidRuleException.INVALID_RULE, "Segment values must not be empty");
        }
        this.key = key;
        this.name = name;
        this.attribute = attribute;
        this.operator = operator;
        this.values = List.copyOf(values);
    }

    /**
     * true nese perdoruesi i perket segmentit (DDD 3.2.4, op-spec e Segment.contains).
     * Kur perdoruesi nuk e ka atributin kthen false. Krahasimi dallon shkronjat e medha nga te voglat.
     */
    public boolean contains(EvaluationContext context) {
        String value = context.getAttribute(attribute);
        if (value == null) {
            return false;
        }
        switch (operator) {
            case EQUALS:
                return value.equals(values.get(0));
            case NOT_EQUALS:
                return !value.equals(values.get(0));
            case IN:
                return values.contains(value);
            case NOT_IN:
                return !values.contains(value);
            default:
                return false;
        }
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getAttribute() {
        return attribute;
    }

    public Operator getOperator() {
        return operator;
    }

    public List<String> getValues() {
        return values;
    }
}
