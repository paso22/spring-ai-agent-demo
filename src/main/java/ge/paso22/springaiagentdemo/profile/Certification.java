package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;

public record Certification(@NotBlank String name, String issuer, String year) {}
