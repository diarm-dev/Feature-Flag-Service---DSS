package com.ubt.featureflags.presentation.evaluation;

import com.ubt.featureflags.business.evaluation.Segment;

import java.util.List;

/** Paraqitja e nje Segment ne pergjigjen JSON. */
public class SegmentResponse {

    private final String key;
    private final String name;
    private final String attribute;
    private final String operator;
    private final List<String> values;

    private SegmentResponse(Segment segment) {
        this.key = segment.getKey();
        this.name = segment.getName();
        this.attribute = segment.getAttribute();
        this.operator = segment.getOperator().name();
        this.values = segment.getValues();
    }

    public static SegmentResponse from(Segment segment) {
        return new SegmentResponse(segment);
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

    public String getOperator() {
        return operator;
    }

    public List<String> getValues() {
        return values;
    }
}
