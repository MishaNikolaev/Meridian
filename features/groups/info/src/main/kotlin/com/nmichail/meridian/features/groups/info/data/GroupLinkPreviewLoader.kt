package com.nmichail.meridian.features.groups.info.data

import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

internal class GroupLinkPreview(
	val title: String,
	val description: String,
	val image: ByteArray?,
)

@Suppress("MagicNumber")
internal object GroupLinkPreviewLoader {

	private val cache = LruCache<String, GroupLinkPreview>(24)
	private val dispatcher = Dispatchers.IO.limitedParallelism(3)

	private val client = OkHttpClient.Builder()
		.proxy(Proxy.NO_PROXY)
		.dns(object : Dns {
			override fun lookup(hostname: String): List<InetAddress> =
				Dns.SYSTEM.lookup(hostname).filter(::isPublicAddress).ifEmpty { throw UnknownHostException(hostname) }
		})
		.followRedirects(false)
		.callTimeout(4, TimeUnit.SECONDS)
		.build()

	suspend fun load(url: String): GroupLinkPreview? = withContext(dispatcher) {
		cache.get(url) ?: try {
			loadPreview(url)?.also { preview -> cache.put(url, preview) }
		} catch (_: IOException) {
			null
		}
	}

	private fun loadPreview(url: String): GroupLinkPreview? {
		val address = url.toHttpUrlOrNull() ?: return null
		val page = read(address, limit = 256L * 1024) { response ->
			val mime = response.body?.contentType()
			mime == null || mime.toString().startsWith("text/html") ||
				mime.toString().startsWith("application/xhtml+xml")
		} ?: return null
		val document = Jsoup.parse(page.bytes.inputStream(), null, page.url.toString())
		val title = metadata(document, "meta[property=og:title]", "meta[name=twitter:title]")
			.ifBlank { document.title() }
		val description = metadata(
			document, "meta[property=og:description]", "meta[name=twitter:description]", "meta[name=description]",
		)
		val imageUrl = metadata(
			document, "meta[property=og:image:secure_url]", "meta[property=og:image]", "meta[name=twitter:image]",
		)
		val image = if (imageUrl.isBlank()) null else page.url.resolve(imageUrl)?.let(::loadImage)
		return GroupLinkPreview(title.take(180), description.take(400), image)
	}

	private fun loadImage(url: HttpUrl): ByteArray? = try {
		read(url, limit = 512L * 1024) { response -> response.body?.contentType()?.type == "image" }
			?.bytes?.takeIf { bytes -> bytes.size <= 512L * 1024 }
	} catch (_: IOException) {
		null
	}

	private fun metadata(document: Document, vararg selectors: String): String = selectors.firstNotNullOfOrNull {
		document.selectFirst(it)?.attr("content")?.trim()?.takeIf(String::isNotEmpty)
	}.orEmpty()

	private fun read(url: HttpUrl, limit: Long, accepts: (Response) -> Boolean): Download? {
		var address = url
		repeat(5) {
			if (!canDownload(address)) {
				return null
			}
			client.newCall(Request.Builder().url(address).build()).execute().use { response ->
				if (response.isRedirect) {
					address = response.header("Location")?.let(address::resolve) ?: return null
				} else {
					return if (response.isSuccessful && accepts(response)) {
						Download(address, response.peekBody(limit + 1).bytes())
					} else {
						null
					}
				}
			}
		}
		return null
	}

	private fun canDownload(url: HttpUrl): Boolean =
		url.isHttps && url.port == HttpUrl.defaultPort(url.scheme) && url.username.isEmpty() && url.password.isEmpty() &&
			'.' in url.host && url.host.any(Char::isLetter) && ':' !in url.host

	private fun isPublicAddress(address: InetAddress): Boolean {
		val bytes = address.address
		val first = bytes[0].toInt() and 0xff
		val second = bytes[1].toInt() and 0xff
		val reserved = if (bytes.size == 4) {
			first == 0 || first >= 224 || (first == 100 && second in 64..127)
		} else {
			first !in 0x20..0x3f
		}
		return !reserved && !address.isAnyLocalAddress && !address.isLoopbackAddress &&
			!address.isLinkLocalAddress && !address.isSiteLocalAddress && !address.isMulticastAddress
	}

	private class Download(
		val url: HttpUrl,
		val bytes: ByteArray
	)
}