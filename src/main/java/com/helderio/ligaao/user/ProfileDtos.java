package com.helderio.ligaao.user;

import jakarta.validation.constraints.Size;

public final class ProfileDtos {
  private ProfileDtos() {}
  public record UpdateProfileRequest(@Size(max = 80) String displayName) {}
}
