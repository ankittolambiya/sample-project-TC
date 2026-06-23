package com.allianz.ta.vega.models.abs;

import java.util.List;
import lombok.Getter;

@Getter
public class Role {
  public List<String> claimRole;
  public String roleName;
  public String party;
  public String self;
}
