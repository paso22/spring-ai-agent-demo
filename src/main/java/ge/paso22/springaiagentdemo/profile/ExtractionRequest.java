package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;

/** A Base CV, plus optional notes about experience not on it. */
record ExtractionRequest(@NotBlank String baseCv, String notes) {}
