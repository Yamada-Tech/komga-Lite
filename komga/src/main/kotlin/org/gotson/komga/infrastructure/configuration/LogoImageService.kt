package org.gotson.komga.infrastructure.configuration

import org.gotson.komga.domain.model.Dimension
import org.gotson.komga.infrastructure.image.ImageAnalyzer
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@Service
class LogoImageService(
  private val imageAnalyzer: ImageAnalyzer,
  private val komgaProperties: KomgaProperties,
) {
  // resolved per call so that a change of komga.config-dir does not leave a stale path
  // (also makes the service usable in tests without a real filesystem)
  private val logoDir: Path
    get() = Paths.get(komgaProperties.configDir ?: "config", "logos")

  fun saveLogoImage(
    imageBytes: ByteArray,
    fileName: String,
  ): String {
    val logoPath = logoDir.resolve(fileName)
    Files.createDirectories(logoDir)
    Files.write(logoPath, imageBytes)
    return fileName
  }

  fun deleteLogoImage(fileName: String) {
    val logoPath = logoDir.resolve(fileName)
    if (Files.exists(logoPath)) {
      Files.delete(logoPath)
    }
  }

  fun getLogoImage(fileName: String): ByteArray? {
    val logoPath = logoDir.resolve(fileName)
    return if (Files.exists(logoPath)) {
      Files.readAllBytes(logoPath)
    } else {
      null
    }
  }

  fun validateLogoImage(imageBytes: ByteArray): Boolean {
    val dimension = imageAnalyzer.getDimension(imageBytes.inputStream()) ?: return false
    return dimension.width == LOGO_SIZE && dimension.height == LOGO_SIZE
  }

  companion object {
    // logo images are fixed at 512x512 px (see SettingsController.uploadLogo)
    private const val LOGO_SIZE = 512
  }
}
