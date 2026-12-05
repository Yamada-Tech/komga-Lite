package org.gotson.komga.interfaces.api.webdav

import org.gotson.komga.domain.persistence.BookRepository
import org.gotson.komga.domain.persistence.LibraryRepository
import org.gotson.komga.domain.persistence.MediaRepository
import org.gotson.komga.domain.persistence.SeriesRepository
import org.gotson.komga.infrastructure.configuration.KomgaSettingsProvider
import org.gotson.komga.interfaces.api.ContentRestrictionChecker
import org.springframework.boot.web.servlet.ServletRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class WebDavConfiguration {
  @Bean
  fun webDavServletRegistration(
    libraryRepository: LibraryRepository,
    seriesRepository: SeriesRepository,
    bookRepository: BookRepository,
    mediaRepository: MediaRepository,
    contentRestrictionChecker: ContentRestrictionChecker,
    komgaSettingsProvider: KomgaSettingsProvider,
  ): ServletRegistrationBean<WebDavServlet> =
    ServletRegistrationBean(
      WebDavServlet(
        libraryRepository,
        seriesRepository,
        bookRepository,
        mediaRepository,
        contentRestrictionChecker,
        komgaSettingsProvider,
      ),
      "$PATH_PREFIX/*",
    )

  companion object {
    const val PATH_PREFIX = "/webdav"
  }
}
