package com.athena.model;

/**
 * The kind of quiz question, which decides how answers are graded.
 * - SINGLE: exactly one correct option (radio buttons)
 * - MULTIPLE: one or more correct options (checkboxes)
 * - TRUE_FALSE: a SINGLE question with just two options
 */
public enum QuestionType {
    SINGLE,
    MULTIPLE,
    TRUE_FALSE
}
