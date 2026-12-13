package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;

public record Education(
    @NotBlank String institution, String qualification, String start, String end) {}
