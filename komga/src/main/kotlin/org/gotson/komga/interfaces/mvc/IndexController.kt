package org.gotson.komga.interfaces.mvc

import jakarta.servlet.ServletContext
import org.gotson.komga.infrastructure.configuration.KomgaSettingsProvider
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class IndexController(
  servletContext: ServletContext,
  val komgaSettingsProvider: KomgaSettingsProvider,
) {
  private val baseUrl: String = "${servletContext.contextPath}/"

  private fun addBranding(model: Model) {
    model.addAttribute("baseUrl", baseUrl)
    model.addAttribute("siteName", komgaSettingsProvider.siteName)
    model.addAttribute("logoAvailable", komgaSettingsProvider.logoImage != null)
  }

  @GetMapping("/")
  fun index(
    model: Model,
  ): String {
    addBranding(model)
    // fork divergence: next-ui was removed, so index-next.html is never shipped;
    // the classic UI is always served (the /next routes would 500 on the missing template)
    return "index"
  }

  @GetMapping(value = ["/classic", "/classic/**"])
  fun indexClassic(model: Model): String {
    addBranding(model)
    return "index"
  }
}
