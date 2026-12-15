package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.Operator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Trupi i kerkeses per nje segment te ri.
 * Shembull: {"key": "kosovo-users", "name": "Perdoruesit nga Kosova", "attribute": "country",
 * "operator": "IN", "values": ["XK"]}
 */
public class SegmentRequest {

    @NotBlank
    private String key;

    @NotBlank
    private String name;

    @NotBlank
    private String attribute;

    @NotNull
    private Operator operator;

    @NotEmpty
    private List<String> values;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAttribute() {
        return attribute;
    }

    public void setAttribute(String attribute) {
        this.attribute = attribute;
    }

    public Operator getOperator() {
        return operator;
    }

    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public List<String> getValues() {
        return values;
    }

    public void setValues(List<String> values) {
        this.values = values;
    }
}
