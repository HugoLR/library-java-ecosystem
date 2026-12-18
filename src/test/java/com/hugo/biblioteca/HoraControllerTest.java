package com.hugo.biblioteca;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HoraController.class)
public class HoraControllerTest {
  
  @Autowired
  MockMvc mockMvc;
  
  @Test
  void getCurrentHour() throws Exception {
    mockMvc.perform(get("/api/hora"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.hora").exists());
  }
  
}
