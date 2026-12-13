package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;

public record Skill(String id, @NotBlank String name, Integer years) {}
