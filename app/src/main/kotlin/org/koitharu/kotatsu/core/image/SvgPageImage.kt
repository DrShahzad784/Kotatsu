package org.koitharu.kotatsu.core.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.Base64
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import org.koitharu.kotatsu.core.util.ext.printStackTraceDebug
import org.koitharu.kotatsu.core.util.ext.toMimeTypeOrNull
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Some image hosts send a page image inside an SVG container: the real picture is split into horizontal strips
 * and every strip is kept as a base64 data url. Android cannot draw such a container, so the strips are decoded
 * one by one and drawn into a single bitmap.
 */
object SvgPageImage {

	private const val MIME_SVG = "image/svg+xml"
	private const val MIME_JPEG = "image/jpeg"
	private const val MAX_BODY_SIZE = 8L * 1024L * 1024L
	private const val MAX_PIXELS = 20_000_000L
	private const val JPEG_QUALITY = 95

	fun isSvg(contentType: String?): Boolean = contentType?.trim()
		?.startsWith(MIME_SVG, ignoreCase = true) == true

	fun isSvgPageFile(file: File): Boolean = file.extension.equals("svg", ignoreCase = true)

	/**
	 * Replaces an SVG page container with a raster image. Any other response is returned unchanged.
	 * The original body is closed when it is read here.
	 */
	suspend fun unwrap(response: Response): Response {
		val body = response.body ?: return response
		if (!isSvg(body.contentType()?.toString()) || body.contentLength() > MAX_BODY_SIZE) {
			return response
		}
		val svg = withContext(Dispatchers.IO) {
			runCatchingCancellable { body.bytes() }.getOrNull()
		} ?: return response
		val raster = withContext(Dispatchers.IO) {
			runCatchingCancellable { render(svg) }.getOrNull()
		}
		response.close()
		return if (raster != null) {
			response.newBuilder()
				.code(200)
				.message("OK")
				.header("Content-Type", MIME_JPEG)
				.body(raster.toResponseBody(MIME_JPEG.toMediaType()))
				.build()
		} else {
			response.newBuilder()
				.body(svg.toResponseBody(MIME_SVG.toMediaType()))
				.build()
		}
	}

	private fun render(svg: ByteArray): ByteArray? {
		val document = Jsoup.parse(String(svg, Charsets.UTF_8), "", Parser.xmlParser())
		val root = document.selectFirst("svg") ?: return null
		val strips = document.select("image").mapNotNull(::parseStrip)
		if (strips.isEmpty()) return null
		val width = root.attr("width").toDimension() ?: strips.maxOf { it.left + it.width }
		val height = root.attr("height").toDimension() ?: strips.maxOf { it.top + it.height }
		if (width <= 0 || height <= 0 || width.toLong() * height > MAX_PIXELS) return null
		val result = createBitmap(width, height)
		val canvas = Canvas(result)
		val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
		for (strip in strips) {
			val bitmap = runCatchingCancellable {
				BitmapDecoderCompat.decode(
					ByteArrayInputStream(strip.data),
					strip.mime.toMimeTypeOrNull(),
				)
			}.onFailure { it.printStackTraceDebug() }.getOrNull() ?: continue
			canvas.drawBitmap(
				bitmap,
				null,
				Rect(strip.left, strip.top, strip.left + strip.width, strip.top + strip.height),
				paint,
			)
			bitmap.recycle()
		}
		return ByteArrayOutputStream().use { out ->
			result.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
			result.recycle()
			out.toByteArray()
		}
	}

	private fun parseStrip(element: Element): Strip? {
		val href = element.attr("href").ifEmpty { element.attr("xlink:href") }
		if (!href.startsWith("data:image/", ignoreCase = true)) return null
		val header = href.substringAfter("data:").substringBefore(',')
		val mime = header.substringBefore(';').takeIf { it.contains('/') } ?: return null
		if (!header.contains("base64", ignoreCase = true)) return null
		val data = runCatchingCancellable {
			Base64.decode(href.substringAfter(','), Base64.DEFAULT)
		}.getOrNull() ?: return null
		return Strip(
			mime = mime,
			data = data,
			left = element.attr("x").toDimension() ?: 0,
			top = element.attr("y").toDimension() ?: 0,
			width = element.attr("width").toDimension() ?: return null,
			height = element.attr("height").toDimension() ?: return null,
		)
	}

	private fun String.toDimension(): Int? = trim().substringBefore('.').toIntOrNull()

	private class Strip(
		val mime: String,
		val data: ByteArray,
		val left: Int,
		val top: Int,
		val width: Int,
		val height: Int,
	)
}
