package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;

public record Achievement(String id, @NotBlank String text) {}
