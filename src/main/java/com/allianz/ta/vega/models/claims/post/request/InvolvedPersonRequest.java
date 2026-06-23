package com.allianz.ta.vega.models.claims.post.request;

import java.util.List;
import lombok.Data;

@Data
public class InvolvedPersonRequest {
  public String personId;
  public List<String> roles;
  public String relationship;
}
