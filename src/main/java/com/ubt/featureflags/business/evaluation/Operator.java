package com.ubt.featureflags.business.evaluation;

/**
 * Operatoret e kushtit te nje segmenti (DDD 3.2.4, op-spec e Segment.contains).
 */
public enum Operator {
    EQUALS,
    NOT_EQUALS,
    IN,
    NOT_IN
}
