package com.hugo.biblioteca;

import java.util.Map;
import java.time.LocalTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class HoraController {
  @GetMapping("/api/hora")
  public Map<String, String> hora() {
    return  Map.of("hora", LocalTime.now().toString());
  }
}
