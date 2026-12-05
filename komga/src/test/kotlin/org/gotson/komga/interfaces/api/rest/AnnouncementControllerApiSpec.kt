package org.gotson.komga.interfaces.api.rest

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc(printOnlyOnFailure = false)
class AnnouncementControllerApiSpec(
  @Autowired private val mockMvc: MockMvc,
) {
  @Test
  @WithMockCustomUser(roles = ["ADMIN"])
  fun `when getting announcements then an empty feed is returned without any external fetch`() {
    mockMvc
      .get("/api/v1/announcements")
      .andExpect {
        status { isOk() }
        jsonPath("$.items.length()") { value(0) }
      }
  }
}
